package com.kyc.core.constants;

public final class SoapConstants {

    public static final String SOAP_FOLDER = "soap/";
    public static final String XML_EXTENSION = ".xml";
    public static final String BODY_PATH = "/*[local-name()='Envelope']/*[local-name()='Body']";
    public static final String FAULT_PATH = BODY_PATH+"/*[local-name()='Fault']";

    public static final String SOAP_CONTENT_TYPE = "text/xml;charset=UTF-8"; // SOAP 1.1

    public static final String SOAP_FAULT_SERVER = "SERVER";
    public static final String SOAP_FAULT_CLIENT = "CLIENT";

    private SoapConstants() {}
}
