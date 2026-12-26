package com.kyc.core.util;

import com.kyc.core.enums.KycChannelEnum;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.util.MultiValueMap;
import org.springframework.web.server.ServerWebExchange;

import java.util.Map;
import java.util.Optional;

import static com.kyc.core.constants.GeneralConstants.CHANNEL;
import static com.kyc.core.constants.TokenConstants.BEARER_TOKEN_PREFIX;

public final class HttpUtil {

    public static String getAuth(ServerWebExchange exchange) {

        HttpHeaders httpHeaders = exchange.getRequest().getHeaders();
        return Optional.ofNullable(httpHeaders.getFirst(HttpHeaders.AUTHORIZATION))
                .map(a -> a.substring(BEARER_TOKEN_PREFIX.length()))
                .orElse(null);

    }

    public static KycChannelEnum getChannelById(ServerWebExchange exchange) {

        HttpHeaders httpHeaders = exchange.getRequest().getHeaders();

        String strChannelId = httpHeaders.getFirst(CHANNEL);
        int channelId = NumberUtils.toInt(strChannelId);

        return KycChannelEnum.getInstance(channelId);
    }

    public static String getQueryParam(ServerWebExchange exchange,String paramName) {

        MultiValueMap<String,String> params = exchange.getRequest().getQueryParams();
        return params.getFirst(paramName);
    }

    private HttpUtil() {}
}
