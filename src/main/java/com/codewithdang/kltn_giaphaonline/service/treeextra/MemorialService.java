package com.codewithdang.kltn_giaphaonline.service.treeextra;

import com.codewithdang.kltn_giaphaonline.constants.PermissionConstants;
import com.codewithdang.kltn_giaphaonline.constants.StatusConstants;
import com.codewithdang.kltn_giaphaonline.dto.request.MemorialReq;
import com.codewithdang.kltn_giaphaonline.dto.response.MemorialRes;
import com.codewithdang.kltn_giaphaonline.entity.Account;
import com.codewithdang.kltn_giaphaonline.exception.AppException;
import com.codewithdang.kltn_giaphaonline.exception.ErrorCode;
import com.codewithdang.kltn_giaphaonline.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import com.codewithdang.kltn_giaphaonline.entity.MemorialMessage;
import com.codewithdang.kltn_giaphaonline.repository.MemorialMessageRepo;

/** Trang tưởng niệm: thắp hương và lời nhớ dành cho người đã mất. */
@Service
@RequiredArgsConstructor
public class MemorialService {
    private final TreeExtraAccess access;
    private final MemorialMessageRepo memorialRepo;
    private final SecurityUtils securityUtils;

    @Transactional(readOnly = true)
    public MemorialRes get(Long personId) {
        TreeExtraAccess.Ctx ctx = access.member(personId);
        Long me = ctx.member().getAccountId();
        boolean writer = access.canWrite(ctx.member());
        List<MemorialRes.Message> messages = memorialRepo.findTop50ByPersonIdOrderByCreatedAtDesc(personId).stream()
                .map(m -> new MemorialRes.Message(m.getId(), m.getAuthorName(), m.getMessage(), m.isIncense(),
                        m.getCreatedAt(), writer || me.equals(m.getAccountId())))
                .toList();
        return new MemorialRes(memorialRepo.countByPersonIdAndIncenseTrue(personId), messages);
    }

    @Transactional
    public void add(Long personId, MemorialReq req) {
        TreeExtraAccess.Ctx ctx = access.member(personId);
        String message = req.message() == null || req.message().isBlank() ? null : req.message().trim();
        boolean deceased = Integer.valueOf(StatusConstants.Life.DECEASED).equals(ctx.person().getLifeStatus());
        if (!deceased || (message == null && !req.incense())) {
            throw new AppException(ErrorCode.MEMORIAL_INVALID);
        }
        Account account = securityUtils.getCurrentAccount();
        MemorialMessage entry = new MemorialMessage();
        entry.setPersonId(personId);
        entry.setAccountId(account.getAccountId());
        entry.setAuthorName(account.getFullName());
        entry.setMessage(message);
        entry.setIncense(req.incense());
        memorialRepo.save(entry);
    }

    /** Người viết tự xoá được; người khác phải có quyền sửa cây. */
    @Transactional
    public void delete(Long messageId) {
        MemorialMessage entry = memorialRepo.findById(messageId)
                .orElseThrow(() -> new AppException(ErrorCode.MEMORIAL_NOT_FOUND));
        TreeExtraAccess.Ctx ctx = access.member(entry.getPersonId());
        if (!ctx.member().getAccountId().equals(entry.getAccountId())) {
            access.require(ctx.category(), PermissionConstants.NODE_WRITE);
        }
        memorialRepo.delete(entry);
    }
}
