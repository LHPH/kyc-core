package com.kyc.core.util;

import com.kyc.core.enums.MessageType;
import com.kyc.core.model.MessageData;
import jakarta.xml.bind.DatatypeConverter;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.ws.FaultAwareWebServiceMessage;
import org.springframework.ws.WebServiceMessage;
import org.springframework.ws.soap.SoapBody;
import org.springframework.ws.soap.SoapEnvelope;
import org.springframework.ws.soap.SoapFaultDetail;
import org.springframework.ws.soap.SoapFaultDetailElement;
import org.springframework.ws.soap.SoapHeader;
import org.springframework.ws.soap.SoapMessage;
import org.springframework.ws.soap.client.SoapFaultClientException;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import javax.xml.namespace.QName;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.time.Instant;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Iterator;

import static com.kyc.core.constants.SoapConstants.FAULT_PATH;

public final class SoapUtil {

    public static Date parseDate(String v) {
        return DatatypeConverter.parseDate(v).getTime();
    }

    public static String printDate(Date v)  {
        Calendar cal = new GregorianCalendar();
        cal.setTime(v);
        return DatatypeConverter.printDate(cal);
    }

    public static SoapMessage getSoapMessage(WebServiceMessage webServiceMessage){
        return (SoapMessage) webServiceMessage;
    }

    public static SoapBody getSoapBody(WebServiceMessage webServiceMessage){

        SoapMessage soapMessage = getSoapMessage(webServiceMessage);
        SoapEnvelope soapEnvelope = soapMessage.getEnvelope();
        return soapEnvelope.getBody();
    }

    public static SoapHeader getSoapHeader(WebServiceMessage webServiceMessage){

        SoapMessage soapMessage = getSoapMessage(webServiceMessage);
        SoapEnvelope soapEnvelope = soapMessage.getEnvelope();
        return soapEnvelope.getHeader();
    }

    public static boolean hasFault(final WebServiceMessage response) {
        if (response instanceof FaultAwareWebServiceMessage) {
            FaultAwareWebServiceMessage faultMessage = (FaultAwareWebServiceMessage) response;
            return faultMessage.hasFault();
        }
        return false;
    }

    public static void throwExceptionIfFault(final WebServiceMessage response){

        if(hasFault(response)){
            throw new SoapFaultClientException((SoapMessage) response);
        }
    }

    public static String getDetailContent(SoapFaultDetail soapFaultDetail, String typeDetail){

        Iterator<SoapFaultDetailElement> it = soapFaultDetail.getDetailEntries();
        String result = null;

        while(it.hasNext()){

            SoapFaultDetailElement element = it.next();

            QName qname = element.getName();
            if(qname.getLocalPart().equals(typeDetail)){
                result = qname.getLocalPart();
                break;
            }
        }
        return result;
    }

    private SoapUtil(){}
}
