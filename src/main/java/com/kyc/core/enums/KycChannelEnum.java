package com.kyc.core.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.stream.Stream;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum KycChannelEnum {

    BRANCH(1),
    MOBILE(2),
    ONLINE(3),
    FTP(4);

    private final int id;

    public static KycChannelEnum getInstance(int id) {
        return Stream.of(values()).filter(value -> value.getId() == id)
                .findFirst()
                .orElseThrow();
    }
}
