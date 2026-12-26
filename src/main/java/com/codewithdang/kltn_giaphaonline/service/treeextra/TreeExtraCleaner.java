package com.codewithdang.kltn_giaphaonline.service.treeextra;

import com.codewithdang.kltn_giaphaonline.service.storage.MinioService;
import com.codewithdang.kltn_giaphaonline.utils.Lookups;
import com.codewithdang.kltn_giaphaonline.utils.TransactionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import com.codewithdang.kltn_giaphaonline.entity.DeletedPerson;
import com.codewithdang.kltn_giaphaonline.repository.DeletedPersonRepo;
import com.codewithdang.kltn_giaphaonline.repository.MemorialMessageRepo;
import com.codewithdang.kltn_giaphaonline.entity.PersonMedia;
import com.codewithdang.kltn_giaphaonline.repository.PersonMediaRepo;
import com.codewithdang.kltn_giaphaonline.repository.PersonProposalRepo;
import com.codewithdang.kltn_giaphaonline.repository.TreeShareRepo;

/** Xoá dữ liệu đi kèm người (ảnh, lời nhớ, đề xuất, link, thùng rác) khi người hoặc nhánh mất hẳn. */
@Component
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class TreeExtraCleaner {
    private final DeletedPersonRepo trashRepo;
    private final TreeShareRepo shareRepo;
    private final PersonMediaRepo mediaRepo;
    private final MemorialMessageRepo memorialRepo;
    private final PersonProposalRepo proposalRepo;
    private final JdbcTemplate jdbc;
    private final MinioService minioService;

    public void deleteForBranches(Collection<Long> categoryIds, Collection<Long> personIds) {
        List<DeletedPerson> trashed = trashRepo.findAllByFamilyCategoryIdIn(categoryIds);
        List<Long> all = new ArrayList<>(personIds);
        all.addAll(Lookups.idsOf(trashed, DeletedPerson::getPersonId));
        deletePersonData(all);
        purge(trashed);
        shareRepo.deleteByFamilyCategoryIdIn(categoryIds);
    }

    /** Xoá hẳn các mục thùng rác cùng ảnh đã giữ lại cho việc khôi phục. */
    public void purge(List<DeletedPerson> items) {
        for (DeletedPerson item : items) {
            jdbc.queryForMap("SELECT ?::jsonb ->> 'avatar_path' AS avatar, ?::jsonb ->> 'grave_image_path' AS grave",
                            item.getPersonJson(), item.getPersonJson())
                    .values().stream().filter(Objects::nonNull)
                    .forEach(path -> deleteAfterCommit(path.toString()));
        }
        trashRepo.deleteAll(items);
    }

    public void deletePersonData(Collection<Long> personIds) {
        if (personIds.isEmpty()) return;
        List<PersonMedia> media = mediaRepo.findAllByPersonIdIn(personIds);
        media.forEach(m -> deleteAfterCommit(m.getPath()));
        mediaRepo.deleteAll(media);
        memorialRepo.deleteByPersonIdIn(personIds);
        proposalRepo.deleteByPersonIdIn(personIds);
    }

    private void deleteAfterCommit(String path) {
        TransactionUtils.afterCommit(() -> minioService.deleteFile(path));
    }
}
