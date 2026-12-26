package com.codewithdang.kltn_giaphaonline.service.event;

import java.util.HashMap;
import java.util.Objects;
import org.springframework.context.event.EventListener;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import com.codewithdang.kltn_giaphaonline.repository.FamilyCategoryRepo;
import com.codewithdang.kltn_giaphaonline.repository.PersonRepo;
import com.codewithdang.kltn_giaphaonline.entity.FamilyCategory;
import com.codewithdang.kltn_giaphaonline.entity.Person;
import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.constants.TypeConstants;
import com.codewithdang.kltn_giaphaonline.constants.AuditConstants;
import com.codewithdang.kltn_giaphaonline.constants.EventFilterConstants;
import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.i18n.Messages;
import com.codewithdang.kltn_giaphaonline.entity.FamilyMember;
import com.codewithdang.kltn_giaphaonline.repository.AccountRepo;
import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import com.codewithdang.kltn_giaphaonline.service.access.FamilyAccessGuard;
import java.time.YearMonth;
import com.codewithdang.kltn_giaphaonline.config.fe.FrontendProperties;
import com.codewithdang.kltn_giaphaonline.dto.request.CreateAuditLogReq;
import com.codewithdang.kltn_giaphaonline.dto.request.email.EmailFamilyEventReminder;
import com.codewithdang.kltn_giaphaonline.dto.request.FamilyEventReq;
import com.codewithdang.kltn_giaphaonline.dto.request.UpdateFamilyEventReq;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilyEventRes;
import com.codewithdang.kltn_giaphaonline.dto.response.PageResponse;
import com.codewithdang.kltn_giaphaonline.entity.Account;
import com.codewithdang.kltn_giaphaonline.entity.Family;
import com.codewithdang.kltn_giaphaonline.entity.FamilyEvent;
import com.codewithdang.kltn_giaphaonline.service.email.EmailOutboxService;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.mapper.FamilyEventMapper;
import com.codewithdang.kltn_giaphaonline.mapper.PageMapper;
import com.codewithdang.kltn_giaphaonline.repository.FamilyEventRepo;
import com.codewithdang.kltn_giaphaonline.repository.FamilyMemberRepo;
import com.codewithdang.kltn_giaphaonline.repository.FamilyRepo;
import com.codewithdang.kltn_giaphaonline.service.auditlog.AuditLogService;
import com.codewithdang.kltn_giaphaonline.service.notification.NotificationService;
import com.codewithdang.kltn_giaphaonline.utils.LunarSolarConverter;
import com.codewithdang.kltn_giaphaonline.utils.SecurityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FamilyEventServiceImpl implements FamilyEventService {
    Messages messages;
    AccountRepo accountRepo;

    static int REMINDER_WINDOW_DAYS = 32;

    FamilyEventRepo familyEventRepo;
    FamilyEventMapper familyEventMapper;
    PageMapper pageMapper;
    FamilyRepo familyRepo;
    AuditLogService auditLogService;
    SecurityUtils securityUtils;
    NotificationService notificationService;
    EmailOutboxService emailOutboxService;
    FrontendProperties frontendProperties;
    FamilyMemberRepo familyMemberRepo;
    FamilyAccessGuard familyAccessGuard;
    PersonRepo personRepo;
    FamilyCategoryRepo familyCategoryRepo;

    /** Tạo sự kiện và tính sẵn ngày diễn ra kế tiếp để job nhắc hẹn chỉ việc so ngày. */
    @Override
    @Transactional
    public FamilyEventRes createEvent(Long familyId, FamilyEventReq req) {
        familyAccessGuard.require(familyId, PermissionConstants.EVENT_MANAGE);
        if (!familyRepo.existsById(familyId)) throw new AppException(ErrorCode.FAMILY_NOT_EXISTED);

        Account account = securityUtils.getCurrentAccount();

        FamilyEvent event = familyEventMapper.toEntity(req);

        if (req.getEventName() != null) {
            event.setEventName(req.getEventName().trim());
        }

        event.setCreatedByAccountId(account.getAccountId());
        event.setFamilyId(familyId);

        normalizeEvent(event);

        LocalDate nextDate = computeNextOccurrence(event, LocalDate.now());
        event.setNextOccurrenceDate(nextDate);

        FamilyEvent savedEvent = familyEventRepo.save(event);

        auditLogService.log(CreateAuditLogReq.builder()
                .familyId(familyId)
                .actorAccountId(account.getAccountId())
                .auditAction(AuditConstants.Action.EVENT_CREATE)
                .entityType(AuditConstants.EntityType.FAMILY)
                .newData(buildEventDataMap(savedEvent))
                .entityId(savedEvent.getFamilyEventId().toString())
                .build());

        return familyEventMapper.toDto(savedEvent);
    }

    /** Cập nhật sự kiện rồi tính lại ngày diễn ra kế tiếp (âm lịch hoặc dương lịch). */
    @Override
    @Transactional
    public FamilyEventRes updateEvent(Long familyId, Long eventId, UpdateFamilyEventReq req) {
        familyAccessGuard.require(familyId, PermissionConstants.EVENT_MANAGE);
        FamilyEvent event = familyEventRepo.findById(eventId)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_EVENT_NOT_EXISTED));

        if (!event.getFamilyId().equals(familyId)) {
            throw new AppException(ErrorCode.FAMILY_EVENT_NOT_IN_FAMILY);
        }

        Map<String, Object> oldData = buildEventDataMap(event);

        familyEventMapper.updateEvent(req, event);

        if (event.getEventName() != null) {
            event.setEventName(event.getEventName().trim());
        }

        normalizeEvent(event);

        LocalDate nextDate = computeNextOccurrence(event, LocalDate.now());
        event.setNextOccurrenceDate(nextDate);

        FamilyEvent savedEvent = familyEventRepo.save(event);

        Account account = securityUtils.getCurrentAccount();
        auditLogService.log(CreateAuditLogReq.builder()
                .familyId(familyId)
                .actorAccountId(account.getAccountId())
                .auditAction(AuditConstants.Action.EVENT_UPDATE)
                .entityType(AuditConstants.EntityType.FAMILY)
                .oldData(oldData)
                .newData(buildEventDataMap(savedEvent))
                .entityId(savedEvent.getFamilyEventId().toString())
                .build());

        return familyEventMapper.toDto(savedEvent);
    }

    @Override
    @Transactional
    public void deleteEvent(Long familyId, Long eventId) {
        familyAccessGuard.require(familyId, PermissionConstants.EVENT_MANAGE);
        FamilyEvent event = familyEventRepo
                .findByFamilyIdAndFamilyEventId(familyId, eventId)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_EVENT_NOT_EXISTED));

        Account account = securityUtils.getCurrentAccount();
        Map<String, Object> oldData = buildEventDataMap(event);

        if (event.getPersonId() == null) {
            familyEventRepo.delete(event);
        } else {
            // Xoá hẳn thì job đêm sẽ tạo lại ngày giỗ này, nên chỉ ẩn đi
            event.setStatus(StatusConstants.FamilyEvent.INACTIVE);
            familyEventRepo.save(event);
        }

        auditLogService.log(CreateAuditLogReq.builder()
                .familyId(familyId)
                .actorAccountId(account.getAccountId())
                .auditAction(AuditConstants.Action.EVENT_DELETE)
                .entityType(AuditConstants.EntityType.FAMILY)
                .oldData(oldData)
                .entityId(eventId.toString())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public FamilyEventRes getEventById(Long eventId) {
        FamilyEvent event = familyEventRepo.findById(eventId)
                .orElseThrow(() -> new AppException(ErrorCode.FAMILY_EVENT_NOT_EXISTED));
        familyAccessGuard.requireMember(event.getFamilyId());

        return familyEventMapper.toDto(event);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<FamilyEventRes> getEventsByFamily(
            Long familyId,
            String keyword,
            String optionEnum,
            Pageable pageable
    ) {
        familyAccessGuard.requireMember(familyId);
        Page<FamilyEvent> events;

        if (EventFilterConstants.UPCOMING.equalsIgnoreCase(optionEnum)) {
            LocalDate today = LocalDate.now();
            LocalDate next30Days = today.plusDays(30);
            events = familyEventRepo.findUpcomingEvents(
                    familyId, keyword, today, next30Days, pageable);
        } else {
            events = familyEventRepo.searchByFamily(
                    familyId, keyword, pageable);
        }

        return pageMapper.toPageResponse(events, familyEventMapper::toDto);
    }

    /**
     * Chạy mỗi ngày lúc 00:01 để cập nhật nextOccurrenceDate cho sự kiện đã qua.
     */
    @Scheduled(cron = "0 1 0 * * ?")
    @Transactional
    public void refreshNextOccurrenceDates() {
        LocalDate today = LocalDate.now();

        List<FamilyEvent> dueEvents =
                familyEventRepo.findAllByNextOccurrenceDateLessThan(today);

        if (dueEvents == null || dueEvents.isEmpty()) return;

        List<FamilyEvent> updatedEvents = new ArrayList<>();

        for (FamilyEvent event : dueEvents) {
            try {
                if (event.getRepeatType() == TypeConstants.RepeatType.NONE) {
                    event.setNextOccurrenceDate(null);
                    updatedEvents.add(event);
                    continue;
                }

                LocalDate nextDate = computeNextOccurrence(event, today);
                if (nextDate != null) {
                    event.setNextOccurrenceDate(nextDate);
                    updatedEvents.add(event);
                }
            } catch (Exception ex) {
                log.error("Failed to refresh event {}: {}", event.getFamilyEventId(), ex.getMessage(), ex);
            }
        }

        if (!updatedEvents.isEmpty()) {
            familyEventRepo.saveAll(updatedEvents);
        }
    }

    /**
     * Chạy mỗi ngày lúc 07:00:
     * - Gửi thông báo hôm nay nếu nextOccurrenceDate == today
     * - Gửi thông báo nhắc trước nếu hôm nay đúng ngày reminder của sự kiện
     */
    @Scheduled(cron = "0 0 7 * * ?")
    @Transactional
    public void sendEventReminders() {
        LocalDate today = LocalDate.now();
        log.info("Running sendEventReminders for date={}", today);
        // Nhắc trước xa nhất là 1 tháng (tối đa 31 ngày) nên lấy rộng hơn một chút
        LocalDate windowEnd = today.plusDays(REMINDER_WINDOW_DAYS);
        List<FamilyEvent> upcomingEvents =
                familyEventRepo.findAllByNextOccurrenceDateBetween(today, windowEnd);

        if (upcomingEvents == null || upcomingEvents.isEmpty()) {
            log.info("No upcoming events found between {} and {}", today, windowEnd);
            return;
        }

        log.info("Found {} upcoming events between {} and {}", upcomingEvents.size(), today, windowEnd);

        for (FamilyEvent event : upcomingEvents) {
            LocalDate nextDate = event.getNextOccurrenceDate();
            if (nextDate == null) {
                log.warn("Skipping event {} because nextOccurrenceDate is null", event.getFamilyEventId());
                continue;
            }

            if (Integer.valueOf(StatusConstants.FamilyEvent.INACTIVE).equals(event.getStatus())) continue;

            boolean isToday = nextDate.isEqual(today);
            boolean isReminderDay = isReminderDue(event.getReminderType(), nextDate, today);

            log.info("Event {} nextDate={} reminderType={} => isToday={} isReminderDay={}",
                    event.getFamilyEventId(), nextDate, event.getReminderType(), isToday, isReminderDay);

            if (isToday) {
                sendEventNotification(event, true);
            } else if (isReminderDay) {
                sendEventNotification(event, false);
            }
        }
    }

    /**
     * Kiểm tra hôm nay có phải ngày nhắc trước theo reminderType không.
     * DAY_3 → nextDate - 3 ngày == today
     */
    private boolean isReminderDue(Integer reminderType, LocalDate nextDate, LocalDate today) {
        if (reminderType == null) return false;
        LocalDate reminderDate = switch (reminderType) {
            case TypeConstants.ReminderEventType.DAY_1 -> nextDate.minusDays(1);
            case TypeConstants.ReminderEventType.DAY_3 -> nextDate.minusDays(3);
            case TypeConstants.ReminderEventType.DAY_7 -> nextDate.minusDays(7);
            case TypeConstants.ReminderEventType.DAY_15 -> nextDate.minusDays(15);
            case TypeConstants.ReminderEventType.MONTH_1 -> nextDate.minusMonths(1);
            default -> throw new IllegalStateException("Unknown reminder type: " + reminderType);
        };
        return reminderDate.isEqual(today);
    }

    /**
     * Nhắc sự kiện cho mọi thành viên đang hoạt động: thông báo trong ứng dụng và email qua hàng đợi outbox.
     *
     * @param isToday true nếu sự kiện diễn ra hôm nay, false nếu là nhắc trước
     */
    private void sendEventNotification(FamilyEvent event, boolean isToday) {
        Long familyId = event.getFamilyId();
        Family family = familyRepo.findById(familyId).orElse(null);
        if (family == null) return;
        String eventDate = event.getNextOccurrenceDate().toString();
        String familyName = family.getFamilyName();
        String eventUrl = frontendProperties.getBaseUrl() + "/family/events";
        Integer reminder = event.getReminderType();

        Integer notifType = isToday ? TypeConstants.NotificationType.FAMILY_EVENT_TODAY : TypeConstants.NotificationType.FAMILY_EVENT_UPCOMING;
        String reminderLabel = messages.vi(
                reminder != null ? "reminder." + TypeConstants.ReminderEventType.nameOf(reminder) : "reminder.default");
        String title = isToday
                ? messages.vi("notification.eventToday.title", event.getEventName())
                : messages.vi("notification.eventUpcoming.title", event.getEventName(), reminderLabel);
        String content = isToday
                ? messages.vi("notification.eventToday.content", event.getEventName(), eventDate)
                : messages.vi("notification.eventUpcoming.content", event.getEventName(), eventDate, reminderLabel);

        // notification in app
        notificationService.createFamilyNotification(
                familyId, null, notifType, title, content,
                event.getFamilyEventId(), "FAMILY_EVENT", eventUrl
        );

        // notification in email
        List<FamilyMember> members = familyMemberRepo.findByFamilyIdAndStatus(familyId, StatusConstants.FamilyMember.ACTIVE);
        Map<Long, Account> accounts =
                Lookups.byId(accountRepo, members, FamilyMember::getAccountId, Account::getAccountId);
        // Qua ngày diễn ra sự kiện thì mail nhắc không còn ý nghĩa.
        Instant expiresAt = event.getNextOccurrenceDate().plusDays(1)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant();
        accounts.values().forEach(recipient -> {
                        String subject = isToday
                    ? messages.vi("email.reminder.subjectToday", event.getEventName())
                    : messages.vi("email.reminder.subjectUpcoming",
                    reminderLabel, event.getEventName());
            emailOutboxService.enqueue(
                        EmailFamilyEventReminder.builder()
                                .toEmail(recipient.getEmail())
                                .subject(subject)
                                .recipientName(recipient.getFullName())
                                .eventName(event.getEventName())
                                .eventDate(eventDate)
                                .familyName(familyName)
                                .eventUrl(eventUrl)
                                .isToday(isToday)
                                .build(),
                        expiresAt
            );
        });

        log.info("Sent {} notification for event {} (family {})",
                isToday ? "today" : "reminder-" + reminder, event.getFamilyEventId(), familyId);
    }

    /**
     * Chuẩn hóa event:
     * - repeatType null => NONE
     * - calendarType null => SOLAR
     * - YEARLY => year = null
     */
    private Map<String, Object> buildEventDataMap(FamilyEvent event) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("eventName", String.valueOf(event.getEventName()));
        data.put("date", event.getDay() + "/" + event.getMonth() + (event.getYear() != null ? "/" + event.getYear() : ""));
        data.put("calendar", TypeConstants.CalendarType.nameOf(event.getCalendarType()));
        data.put("repeat", TypeConstants.RepeatType.nameOf(event.getRepeatType()));
        if (event.getLocation() != null) data.put("location", event.getLocation());
        if (event.getNote() != null) data.put("note", event.getNote());
        return data;
    }

    private void normalizeEvent(FamilyEvent event) {
        if (event.getStatus() == null) {
            event.setStatus(StatusConstants.FamilyEvent.ACTIVE);
        }

        if (event.getRepeatType() == null) {
            event.setRepeatType(TypeConstants.RepeatType.NONE);
        }

        if (event.getCalendarType() == null) {
            event.setCalendarType(TypeConstants.CalendarType.SOLAR);
        }

        if (event.getRepeatType() == TypeConstants.RepeatType.YEARLY || event.getRepeatType() == TypeConstants.RepeatType.MONTHLY) {
            event.setYear(null);
        }
    }

    /**
     * Tính ngày diễn ra tiếp theo.
     * NONE:
     * - Cần có day/month/year.
     * - Nếu ngày đã qua => null.
     * YEARLY:
     * - Chỉ cần day/month.
     * - Nếu năm nay chưa tới => trả năm nay.
     * - Nếu năm nay qua rồi => trả năm sau.
     * LUNAR:
     * - Tạm thời chưa xử lý convert âm -> dương.
     */
    private LocalDate computeNextOccurrence(FamilyEvent event, LocalDate fromDate) {
        if (event == null || fromDate == null) {
            return null;
        }

        Integer day = event.getDay();
        Integer month = event.getMonth();
        Integer year = event.getYear();

        if (day == null) {
            return null;
        }

        Integer repeatType = event.getRepeatType() == null ? TypeConstants.RepeatType.NONE : event.getRepeatType();

        if (event.getCalendarType() == TypeConstants.CalendarType.LUNAR) {
            if (repeatType == TypeConstants.RepeatType.MONTHLY) {
                return computeLunarMonthlyOccurrence(day, fromDate);
            }
            return computeLunarYearlyOccurrence(day, month, fromDate, repeatType);
        }

        try {
            if (repeatType == TypeConstants.RepeatType.MONTHLY) {
                // tính toán ngày dương lịch
                return computeSolarMonthlyOccurrence(day, fromDate);
            }
            if (month == null) {
                return null;
            }
            if (repeatType == TypeConstants.RepeatType.YEARLY) {
                return computeYearlyOccurrence(day, month, fromDate);
            }
            return computeOneTimeOccurrence(day, month, year, fromDate);
        } catch (DateTimeException ex) {
            log.warn(
                    "Invalid event date. eventId={}, day={}, month={}, year={}",
                    event.getFamilyEventId(), day, month, year
            );
            return null;
        }
    }

    /*
    Tính ngày diễn ra tiếp theo của sự kiện dựa vào fromDate.
    Xử lý riêng cho lịch Âm/Dương, loại lặp lại (YEARLY hay NONE).
    Trả về null nếu không còn dịp tiếp theo hoặc dữ liệu không hợp lệ.
     */
    private LocalDate computeOneTimeOccurrence(
            Integer day,
            Integer month,
            Integer year,
            LocalDate fromDate
    ) {
        if (year == null) {
            return null;
        }

        LocalDate candidate = LocalDate.of(year, month, day);

        return candidate.isBefore(fromDate) ? null : candidate;
    }

    /*
    Tính ngày diễn ra cho sự kiện một lần (NONE):
    nếu ngày đó không qua fromDate thì trả về chính ngày đó, nếu đã qua trả null.
     */
    private LocalDate computeYearlyOccurrence(
            Integer day,
            Integer month,
            LocalDate fromDate
    ) {
        LocalDate candidate = dayInMonth(fromDate.getYear(), month, day);

        if (!candidate.isBefore(fromDate)) {
            return candidate;
        }

        return dayInMonth(fromDate.getYear() + 1, month, day);
    }

    /** Ngày không tồn tại trong tháng (vd 29/02 năm thường) được dời về ngày cuối tháng. */
    private LocalDate dayInMonth(int year, int month, int day) {
        YearMonth yearMonth = YearMonth.of(year, month);
        return yearMonth.atDay(Math.min(day, yearMonth.lengthOfMonth()));
    }

    /*
    Tính ngày diễn ra cho sự kiện lặp hàng năm (YEARLY) theo lịch Dương: 
    nếu ngày tháng trong năm hiện tại chưa qua fromDate thì dùng năm hiện tại, nếu qua rồi thì dùng năm sau.
     */
    private LocalDate computeLunarYearlyOccurrence(
            Integer lunarDay,
            Integer lunarMonth,
            LocalDate fromDate,
            Integer repeatType
    ) {
        try {
            // năm âm xấp xỉ = năm dương
            LocalDate candidate = lunarDate(lunarDay, lunarMonth, fromDate.getYear());

            if (!candidate.isBefore(fromDate)) {
                return candidate;
            }

            // đã qua trong năm nay → thử năm sau
            return lunarDate(lunarDay, lunarMonth, fromDate.getYear() + 1);


        } catch (Exception e) {
            log.warn("Cannot convert lunar date {}/{} for year {}: {}",
                    lunarDay, lunarMonth, fromDate.getYear(), e.getMessage());
            return null;
        }
    }

    /*
        Tính ngày dương lịch cho lặp lại theo tháng
     */
    private LocalDate computeSolarMonthlyOccurrence(Integer day, LocalDate fromDate) {
        try {
            LocalDate candidate = LocalDate.of(fromDate.getYear(), fromDate.getMonthValue(), day);
            if (!candidate.isBefore(fromDate)) {
                return candidate;
            }
        } catch (DateTimeException ignored) {
            log.error("Date does not exist: {}", ignored.getMessage());
        }
        LocalDate nextMonth = fromDate.plusMonths(1).withDayOfMonth(1);
        return nextMonth.withDayOfMonth(Math.min(day, nextMonth.lengthOfMonth()));
    }

    /*
        Tính chuyển đổi ngày âm lịch sang dương lịch theo hàng tháng
     */
    private LocalDate computeLunarMonthlyOccurrence(Integer lunarDay, LocalDate fromDate) {
        for (int offset = 0; offset <= 3; offset++) {
            LocalDate probe = fromDate.plusMonths(offset);
            try {
                // lấy tháng âm chính xác từ ngày dương
                int[] lunar = LunarSolarConverter.solarToLunar(probe);
                int lunarMonth = lunar[1];
                int lunarYear = lunar[2];
                LocalDate candidate = LunarSolarConverter.lunarToSolar(lunarDay, lunarMonth, lunarYear, false);
                if (!candidate.isBefore(fromDate)) {
                    return candidate;
                }
            } catch (Exception ignored) {
                log.debug("Invalid lunar date: {}/{}", lunarDay, probe);
            }
        }
        log.warn("Cannot compute lunar monthly occurrence for lunarDay={}", lunarDay);
        return null;
    }

    /** Tháng âm thiếu không có ngày 30: giỗ vào ngày 29. */
    private LocalDate lunarDate(int day, int month, int year) {
        LocalDate date = LunarSolarConverter.lunarToSolar(day, month, year, false);
        return LunarSolarConverter.solarToLunar(date)[0] == day ? date : date.minusDays(1);
    }

    /**
     * Lịch giỗ tự động: mỗi người đã mất có ngày mất được một sự kiện âm lịch lặp hằng năm. Chạy sau nửa đêm
     * (trước job nhắc hẹn) và khi ứng dụng khởi động. Đổi tên hoặc ngày mất thì sự kiện đổi theo; giờ, nơi cúng,
     * ghi chú và kiểu nhắc do dòng họ chỉnh được giữ nguyên.
     */
    @Scheduled(cron = "${app.memorial.cron:0 5 0 * * *}", zone = "${app.timezone}")
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void syncMemorialEvents() {
        List<Person> deceased =
                personRepo.findAllByLifeStatusAndDeathDateIsNotNull(StatusConstants.Life.DECEASED);
        Map<Long, FamilyCategory> categories = Lookups.byId(familyCategoryRepo, deceased,
                Person::getFamilyCategoryId, FamilyCategory::getFamilyCategoryId);
        Map<Long, Family> families = Lookups.byId(familyRepo, categories.values(),
                FamilyCategory::getFamilyId, Family::getFamilyId);
        Map<Long, FamilyEvent> stale = new HashMap<>();
        familyEventRepo.findAllByPersonIdIsNotNull().forEach(event -> stale.put(event.getPersonId(), event));

        List<FamilyEvent> changed = new ArrayList<>();
        for (Person person : deceased) {
            FamilyCategory category = categories.get(person.getFamilyCategoryId());
            Family family = category == null ? null : families.get(category.getFamilyId());
            if (family == null || family.getOwnerAccountId() == null) continue;

            int[] lunar = LunarSolarConverter.solarToLunar(person.getDeathDate());
            String name = messages.vi("memorial.eventName", person.getFullName());
            FamilyEvent event = stale.remove(person.getPersonId());
            if (event == null) {
                event = FamilyEvent.builder()
                        .familyId(family.getFamilyId())
                        .personId(person.getPersonId())
                        .createdByAccountId(family.getOwnerAccountId())
                        .calendarType(TypeConstants.CalendarType.LUNAR)
                        .repeatType(TypeConstants.RepeatType.YEARLY)
                        .reminderType(TypeConstants.ReminderEventType.DAY_3)
                        .status(StatusConstants.FamilyEvent.ACTIVE)
                        .build();
            } else if (Objects.equals(event.getDay(), lunar[0]) && Objects.equals(event.getMonth(), lunar[1])
                    && name.equals(event.getEventName())) {
                continue;
            }
            event.setEventName(name);
            event.setDay(lunar[0]);
            event.setMonth(lunar[1]);
            event.setNextOccurrenceDate(computeNextOccurrence(event, LocalDate.now()));
            changed.add(event);
        }
        familyEventRepo.saveAll(changed);
        // Người đã bị xoá khỏi cây hoặc sửa lại thành còn sống
        familyEventRepo.deleteAll(stale.values());
        log.info("Memorial sync: {} created or updated, {} removed", changed.size(), stale.size());
    }
}
