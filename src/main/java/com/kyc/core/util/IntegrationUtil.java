package com.kyc.core.util;

import com.kyc.core.enums.MessageType;
import com.kyc.core.model.MessageData;

import static com.kyc.core.constants.IntegrationConstants.RESPONSE_FORMAT;

public final class IntegrationUtil {

    public static String getTcpResponseFromMessage(MessageData messageData){

        return String.format(
                RESPONSE_FORMAT,
                messageData.getCode(),
                messageData.getMessage(),
                messageData.getType().name()
        );
    }

    public static MessageData createMessageDataFromTcpResponse(String message){

        MessageData messageData = new MessageData();
        String [] parts = message.split("\\|");
        messageData.setCode(parts[0]);
        messageData.setMessage(parts[1]);
        messageData.setType(MessageType.valueOf(parts[2]));

        return messageData;
    }

    private IntegrationUtil(){}
}
