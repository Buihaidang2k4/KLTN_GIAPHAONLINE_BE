package com.codewithdang.kltn_giaphaonline.dto.request;


import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SubscriptionPlanReq {

    @NotNull(message = "{validation.plan.name.required}")
    String namePlan;

    @NotBlank(message = "{validation.plan.code.required}")
    @Size(max = 50, message = "{validation.plan.code.tooLong}")
    String code;

    @Size(max = 500, message = "{validation.description.tooLong}")
    String description;

    @NotNull(message = "{validation.plan.price.required}")
    @DecimalMin(value = "0.00", message = "{validation.plan.price.min}")
    BigDecimal price;

    @NotBlank(message = "{validation.plan.currency.required}")
    @Size(min = 3, max = 3, message = "{validation.plan.currency.length}")
    String currency;

    @NotNull(message = "{validation.plan.maxMembers.required}")
    @Min(value = 1, message = "{validation.plan.maxMembers.min}")
    Integer maxPerson;

    @NotNull(message = "{validation.plan.maxAdmins.required}")
    @Min(value = 1, message = "{validation.plan.maxAdmins.min}")
    Integer maxAdmin;

    @NotNull(message = "{validation.plan.maxStorage.required}")
    @Min(value = 0, message = "{validation.plan.maxStorage.min}")
    Integer maxStorageMb;

    @NotNull(message = "{validation.plan.duration.required}")
    @Min(value = 0, message = "{validation.plan.duration.min}")
    Integer durationMonth;

    @Min(value = 0, message = "{validation.activeFlag.range}")
    @jakarta.validation.constraints.Max(value = 1, message = "{validation.activeFlag.range}")
    Integer isActive;
}