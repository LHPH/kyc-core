package com.kyc.core.soap;

import com.kyc.core.constants.SoapConstants;
import com.kyc.core.enums.MessageType;
import com.kyc.core.model.MessageData;
import lombok.Getter;
import org.apache.commons.lang3.ObjectUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.io.IOException;
import java.io.StringReader;
import java.time.Instant;

import static com.kyc.core.constants.SoapConstants.FAULT_PATH;

@Getter
public class SoapParser {

    private final DocumentBuilderFactory factory;


    public SoapParser() throws Exception {

        factory = DocumentBuilderFactory.newInstance();

        factory.setNamespaceAware(true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl",true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities",false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities",false);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD,"");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA,"");
    }

    public Document getDocument(String xml) throws ParserConfigurationException, IOException, SAXException {
        return factory.newDocumentBuilder()
                .parse(new InputSource(new StringReader(xml)));
    }

    public String getValueFromDoc(Document document, String xpathExpression) throws XPathExpressionException {

        XPath xpath = XPathFactory.newInstance().newXPath();
        return xpath.evaluate(xpathExpression, document);
    }

    public String getValueFromNode(Node node, String xpathExpression) throws XPathExpressionException {

        XPath xpath = XPathFactory.newInstance().newXPath();
        return xpath.evaluate(xpathExpression, node);
    }

    public NodeList getNodeListFromDoc(Document document, String xpathExpression) throws XPathExpressionException {

        XPath xpath = XPathFactory.newInstance().newXPath();
        return (NodeList) xpath.evaluate(xpathExpression, document, XPathConstants.NODESET);
    }

    public Node getNodeFromDoc(Document document, String xpathExpression) throws XPathExpressionException {

        XPath xpath = XPathFactory.newInstance().newXPath();
        return (Node) xpath.evaluate(xpathExpression, document, XPathConstants.NODE);
    }

    public MessageData parseFaultDocument(Document document) throws XPathExpressionException {

        XPath xpath = XPathFactory.newInstance().newXPath();

        String expression = FAULT_PATH+"/*[local-name()='detail']/*[local-name()='error']";

        Node node = (Node) xpath.evaluate(expression,document, XPathConstants.NODE);

        Instant time = Instant.parse(xpath.evaluate("./*[local-name()='time']/text()",node));

        MessageData messageData = new MessageData();
        messageData.setCode(xpath.evaluate("./*[local-name()='code']/text()", node));
        messageData.setMessage(xpath.evaluate("./*[local-name()='message']/text()", node));
        messageData.setType(MessageType.resolve(xpath.evaluate("./*[local-name()='type']/text()",node),MessageType.ERROR));
        messageData.setTime(time);

        return messageData;
    }

    public String getFaultDefinitionDocument(Document document) throws XPathExpressionException {

        XPath xpath = XPathFactory.newInstance().newXPath();

        String expression = FAULT_PATH + "/*[local-name()='faultcode']/text()";

        String faultCode = ObjectUtils.getIfNull(xpath.evaluate(expression,document),"Server");
        if(faultCode.contains("Client")){
            return SoapConstants.SOAP_FAULT_CLIENT;
        }
        return SoapConstants.SOAP_FAULT_SERVER;
    }


}
