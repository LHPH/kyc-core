package com.kyc.core.soap;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static com.kyc.core.constants.SoapConstants.SOAP_FOLDER;
import static com.kyc.core.constants.SoapConstants.XML_EXTENSION;

public class SoapTemplateRenderer {

    private final TemplateEngine engine;

    public SoapTemplateRenderer(TemplateEngine engine, String prefix) {

        this.engine = engine;

        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix(prefix);
        resolver.setSuffix(XML_EXTENSION);
        resolver.setTemplateMode(TemplateMode.XML);
        resolver.setCharacterEncoding(StandardCharsets.UTF_8.name());
        this.engine.setTemplateResolver(resolver);
    }

    public SoapTemplateRenderer(TemplateEngine engine) {
        this(engine,SOAP_FOLDER);
    }

    public String render(String template, Map<String, Object> variables) {
        var context = new Context();
        context.setVariables(variables);
        return engine.process(template, context);
    }
}
