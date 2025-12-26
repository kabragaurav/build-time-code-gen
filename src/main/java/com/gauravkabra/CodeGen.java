package com.gauravkabra;

import com.github.mustachejava.DefaultMustacheFactory;
import com.github.mustachejava.Mustache;
import com.github.mustachejava.MustacheFactory;
import org.w3c.dom.*;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.*;
import java.util.*;

public class CodeGen {

    public static void main(String[] args) throws Exception {

        // Maven ALWAYS runs from project root
        File xml = new File("src/main/resources/schema/user.xml");

        Document doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .parse(xml);

        Element entity = (Element) doc.getElementsByTagName("entity").item(0);

        String className = entity.getAttribute("name");
        String packageName = entity.getAttribute("package");

        NodeList fieldNodes = entity.getElementsByTagName("field");

        List<Map<String, Object>> fields = new ArrayList<>();

        for (int i = 0; i < fieldNodes.getLength(); i++) {
            Element f = (Element) fieldNodes.item(i);

            String name = f.getAttribute("name");

            Map<String, Object> field = new HashMap<>();
            field.put("name", name);
            field.put("type", f.getAttribute("type"));
            field.put("capitalizedName",
                    Character.toUpperCase(name.charAt(0)) + name.substring(1));
            field.put("last", i == fieldNodes.getLength() - 1);

            fields.add(field);
        }

        Map<String, Object> model = new HashMap<>();
        model.put("className", className);
        model.put("packageName", packageName);
        model.put("fields", fields);

        // Load from classpath (NOT filesystem)
        MustacheFactory mf = new DefaultMustacheFactory();
        Mustache mustache = mf.compile("templates/entity.mustache");

        File outRoot = new File("target/generated-sources");
        File pkgDir = new File(outRoot, packageName.replace('.', '/'));
        pkgDir.mkdirs();

        File javaFile = new File(pkgDir, className + ".java");

        try (Writer writer = new FileWriter(javaFile)) {
            mustache.execute(writer, model).flush();
        }

        System.out.println("Generated: " + javaFile.getAbsolutePath());
    }
}
