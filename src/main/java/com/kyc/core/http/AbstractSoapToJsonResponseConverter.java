package com.kyc.core.http;

import com.kyc.core.constants.SoapConstants;
import com.kyc.core.model.MessageData;
import com.kyc.core.model.web.ResponseData;
import com.kyc.core.soap.SoapParser;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.server.ServerWebExchange;
import org.w3c.dom.Document;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

import javax.xml.xpath.XPathExpressionException;

@Slf4j
@Getter
@RequiredArgsConstructor
public abstract class AbstractSoapToJsonResponseConverter {

    private final JsonMapper jsonMapper;
    private final SoapParser soapParser;

    protected Mono<String> handleSoapResponse(ServerWebExchange exchange, String body) {

        try{
            Document document = soapParser.getDocument(body);

            ServerHttpResponse response = exchange.getResponse();
            HttpStatusCode httpStatusCode = response.getStatusCode();
            response.getHeaders().remove("SOAPAction");
            response.getHeaders().remove(HttpHeaders.ACCEPT);

            if(HttpStatus.OK.equals(httpStatusCode)){
                return handlingSuccessfulResponse(exchange, body, document);
            }
            else{
                return handlingFailedResponse(exchange,body,document);
            }
        }
        catch(Exception e){
            log.error("Unexpected error",e);
            return Mono.error(e);
        }
    }

    protected Mono<String> handlingFailedResponse(ServerWebExchange exchange, String body, Document document) throws XPathExpressionException {

        String soapFaultDefinition = soapParser.getFaultDefinitionDocument(document);
        HttpStatus errorCode =
                SoapConstants.SOAP_FAULT_CLIENT.equals(soapFaultDefinition)
                        ? HttpStatus.BAD_REQUEST : HttpStatus.INTERNAL_SERVER_ERROR;
        exchange.getResponse().setStatusCode(errorCode);

        MessageData error = soapParser.parseFaultDocument(document);
        return Mono.just(jsonMapper.writeValueAsString(ResponseData.of(error)));
    }

    public abstract Mono<String> handlingSuccessfulResponse(ServerWebExchange exchange, String body, Document document) throws XPathExpressionException;
}
