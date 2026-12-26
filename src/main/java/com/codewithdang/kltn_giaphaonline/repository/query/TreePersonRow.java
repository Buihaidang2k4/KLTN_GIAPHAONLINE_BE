package com.codewithdang.kltn_giaphaonline.repository.query;

import com.codewithdang.kltn_giaphaonline.entity.Person;
import lombok.Data;

import java.time.LocalDate;

/**
 * Một người trên cây gia phả ở dạng phẳng, là đầu vào chung để dựng node trả về cho FE.
 */
@Data
public class TreePersonRow {
    private Long personId;
    private Long fatherId;
    private String fatherName;
    private Long motherId;
    private String motherName;
    private Long generation;
    private String fullName;
    private Integer gender;
    private String avatarPath;
    private String biography;
    private String phoneNumber;
    private LocalDate birthDate;
    private LocalDate deathDate;
    private Integer lifeStatus;
    private String originPlace;
    private String placeOfResidence;
    private boolean inFamily;
    private Long birthOrder;
    private Integer childType;
    private boolean hasGrave;
    /** Ngày dương của lần giỗ kế tiếp. */
    private LocalDate memorialDate;

    /** Chuyển entity vừa lưu thành cùng dạng dữ liệu với kết quả query cây. */
    public static TreePersonRow from(Person person, Person father, Person mother, boolean inFamily) {
        TreePersonRow row = new TreePersonRow();
        row.setPersonId(person.getPersonId());
        if (father != null) {
            row.setFatherId(father.getPersonId());
            row.setFatherName(father.getFullName());
        }
        if (mother != null) {
            row.setMotherId(mother.getPersonId());
            row.setMotherName(mother.getFullName());
        }
        row.setGeneration(person.getGeneration());
        row.setFullName(person.getFullName());
        row.setGender(person.getGender());
        row.setAvatarPath(person.getAvatarPath());
        row.setBiography(person.getBiography());
        row.setPhoneNumber(person.getPhoneNumber());
        row.setBirthDate(person.getBirthDate());
        row.setDeathDate(person.getDeathDate());
        row.setLifeStatus(person.getLifeStatus());
        row.setOriginPlace(person.getOriginPlace());
        row.setPlaceOfResidence(person.getPlaceOfResidence());
        row.setInFamily(inFamily);
        row.setBirthOrder(person.getBirthOrder());
        row.setChildType(person.getChildType());
        return row;
    }
}
