package com.codewithdang.kltn_giaphaonline.mapper;

import com.codewithdang.kltn_giaphaonline.entity.SubscriptionPlan;
import com.codewithdang.kltn_giaphaonline.dto.response.FamilySubscriptionRes;
import com.codewithdang.kltn_giaphaonline.entity.FamilySubscription;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FamilySubscriptionMapper {

    @Mapping(target = "subscriptionPlanId", source = "subscription.subscriptionPlanId")
    @Mapping(target = "createdAt", source = "subscription.createdAt")
    @Mapping(target = "updatedAt", source = "subscription.updatedAt")
    @Mapping(target = "planName", source = "plan.namePlan")
    @Mapping(target = "planCode", source = "plan.code")
    @Mapping(target = "price", source = "plan.price")
    @Mapping(target = "maxPerson", source = "plan.maxPerson")
    @Mapping(target = "maxAdmin", source = "plan.maxAdmin")
    @Mapping(target = "maxStorageMb", source = "plan.maxStorageMb")
    @Mapping(target = "durationMonth", source = "plan.durationMonth")
    FamilySubscriptionRes toRes(FamilySubscription subscription, SubscriptionPlan plan);
}
