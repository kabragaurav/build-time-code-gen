# Code Generation at Build Time
by Gaurav Kabra
------------------------------

You declare what you want as a config (XML or JSON) and a generator tool produces concrete source code automatically during the build.
You never write or modify the generated code manually. You only modify the config and regenerate the code.

During build (`mvn clean compile`), the plugin runs:
1. XML is loaded and parsed into an object model which is language-agnostic.

E.g.

```xml
<entity name="User" package="com.gauravkabra">
    <field name="id" type="Long"/>
    <field name="name" type="String"/>
    <field name="isActive" type="Boolean"/>
</entity>
```

is parsed into:

```
Entity(name="User", fields=[id, name, isActive])
```

2. The generator loops over the object model and uses templates - it substitutes the values from the object model into the templates to produce concrete source code.
    We will be using Mustache templates here.

```
package {{packageName}};

public class {{className}} {

{{#fields}}
    private {{type}} {{name}};
{{/fields}}

    public {{className}}(
{{#fields}}
        {{type}} {{name}}{{^last}},{{/last}}
{{/fields}}
    ) {
{{#fields}}
        this.{{name}} = {{name}};
{{/fields}}
    }

{{#fields}}
    public {{type}} get{{capitalizedName}}() {
        return {{name}};
    }

    public void set{{capitalizedName}}({{type}} {{name}}) {
        this.{{name}} = {{name}};
    }

{{/fields}}
}
```

`^` means inverted section. 

```
{{^last}}
   ...
{{/last}}
```

This means "Render this block only if last is false or missing".

3. The generated code is placed in the appropriate directory (e.g. `target/generated-sources`), and the build process continues, compiling the generated code along with any other source code.
   Compiler treats them like handwritten code.

```java
package com.gauravkabra;

public class User {

    private Long id;
    private String name;
    private Boolean isActive;

    public User(
        Long id,
        String name,
        Boolean isActive
    ) {
        this.id = id;
        this.name = name;
        this.isActive = isActive;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

}
```

In summary, the entire process is:

```
Config (XML) → Parser → Object Model → Templates → Java source → Compile
```

## Need of Code Generation at Build Time
1. **Reduce Boilerplate**: Writing repetitive code manually is error-prone and time-consuming. Code generation automates this, ensuring consistency and reducing human error.
2. **Maintainability**: When requirements change, you only need to update the config and regenerate the code, rather than modifying multiple source files.
3. **Consistency**: Generated code follows a uniform structure and style, making it easier to read and maintain.
4. **Productivity**: Developers can focus on business logic rather than boilerplate code, speeding up development cycles.
5. **Scalability**: As projects grow, managing code manually becomes cumbersome. Code generation scales better with larger codebases.
6. **Integration with Build Tools**: Modern build tools (like Maven, Gradle) support plugins for code generation, making it easy to integrate into existing workflows.
7. **Customization**: Templates can be customized to fit specific project needs, allowing for flexibility in the generated code structure.
8. **Documentation**: Generated code can include comments and documentation based on the config, improving code clarity.
9. **Cross-Language Support**: Code generation can be used to produce code in multiple programming languages from the same config, facilitating multi-language projects.
10. **Rapid Prototyping**: Quickly generate code for prototypes or proof-of-concept projects, allowing for faster iteration and feedback.
11. **Testing**: Generated code can include test stubs or mock implementations, aiding in unit testing and integration testing efforts.

## Mustache.java
The repo can be found [here](https://github.com/spullara/mustache.java).
Mustache.java is a Java implementation of the Mustache templating engine. 
It allows you to create templates with placeholders that can be dynamically replaced with data at runtime. 
Mustache follows a logic-less template philosophy, meaning that it focuses on separating the presentation layer from the business logic.

We compile the template with `MustacheFactory` and execute/render the template into a `Writer` by providing a context object that contains the data to be substituted into the template.

`pom.xml`
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
                             http://maven.apache.org/xsd/maven-4.0.0.xsd">

    <modelVersion>4.0.0</modelVersion>

    <groupId>com.example.codegen</groupId>
    <artifactId>codegen</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.source>22</maven.compiler.source>
        <maven.compiler.target>22</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <dependency>
            <groupId>com.github.spullara.mustache.java</groupId>
            <artifactId>compiler</artifactId>
            <version>0.9.10</version>
        </dependency>

        <dependency>
            <groupId>xerces</groupId>
            <artifactId>xercesImpl</artifactId>
            <version>2.12.2</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>

            <!-- Compile Java (including generator) -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.13.0</version>
            </plugin>

            <!-- Run code generator AFTER compile -->
            <plugin>
                <groupId>org.codehaus.mojo</groupId>
                <artifactId>exec-maven-plugin</artifactId>
                <version>3.1.0</version>
                <executions>
                    <execution>
                        <id>run-codegen</id>
                        <phase>compile</phase>
                        <goals>
                            <goal>java</goal>
                        </goals>
                        <configuration>
                            <mainClass>com.gauravkabra.CodeGen</mainClass>
                            <classpathScope>compile</classpathScope>
                        </configuration>
                    </execution>
                </executions>
            </plugin>

            <!-- Add generated sources so compiler sees them -->
            <plugin>
                <groupId>org.codehaus.mojo</groupId>
                <artifactId>build-helper-maven-plugin</artifactId>
                <version>3.5.0</version>
                <executions>
                    <execution>
                        <id>add-generated</id>
                        <phase>compile</phase>
                        <goals>
                            <goal>add-source</goal>
                        </goals>
                        <configuration>
                            <sources>
                                <source>target/generated-sources</source>
                            </sources>
                        </configuration>
                    </execution>
                </executions>
            </plugin>

        </plugins>
    </build>

</project>
```

## Example 1
`hello.mustache` (Template file)

````
Hello, {{name}}!
````

`CodeGen.java` (Generator code)

```java
import com.github.mustachejava.DefaultMustacheFactory;
import com.github.mustachejava.Mustache;
import com.github.mustachejava.MustacheFactory;

import java.io.StringWriter;
import java.util.Map;

public class MustacheExample {
    public static void main(String[] args) {
        MustacheFactory mf = new DefaultMustacheFactory();
        Mustache mustache = mf.compile("hello.mustache");

        Map<String, Object> data = Map.of("name", "Gaurav");

        StringWriter writer = new StringWriter();
        mustache.execute(writer, data).flush();

        System.out.println(writer.toString());
    }
}
```

Will output: `Hello, Gaurav!`

## Example 2

`users.mustache` (Template file)

```
Users:
{{#users}}
  - {{name}} ({{email}})
{{/users}}
```

`CodeGen.java` (Generator stub)

```java
List<Map<String,Object>> users = List.of(
    Map.of("name","Gaurav","email","gaurav@java.com"),
    Map.of("name","Keshav","email","keshav@python.com")
);

Map<String,Object> model = Map.of("users", users);

Mustache m = mf.compile("users.mustache");
m.execute(new StringWriter(), model).flush();
```

Will output:

```
Users:
  - Gaurav (gaurav@java.com)
  - Keshav (keshav@python.com)
```

## Project Structure

```
codegen/
├── pom.xml
├── src/main/java/com.gauravkabra/
│   └── CodeGenerator.java
├── src/main/resources/
│   ├── schema/
│   │   └── user.xml
│   └── templates/
│       └── entity.mustache
└── target/
    └── generated-sources/com.gauravkabra/
        └── User.java
```

This is how OpenAPI Generator, Protocol Buffers, Thrift, Avro, and many other tools work under the hood and wired in Maven.

## Output

`mvn clean compile`:

```
/Users/gauravkabra/Library/Java/JavaVirtualMachines/openjdk-22.0.2/Contents/Home/bin/java -Dmaven.multiModuleProjectDirectory=/Users/gauravkabra/Desktop/codegen -Djansi.passthrough=true -Dmaven.home=/Applications/IntelliJ IDEA CE.app/Contents/plugins/maven/lib/maven3 -Dclassworlds.conf=/Applications/IntelliJ IDEA CE.app/Contents/plugins/maven/lib/maven3/bin/m2.conf -Dmaven.ext.class.path=/Applications/IntelliJ IDEA CE.app/Contents/plugins/maven/lib/maven-event-listener.jar -javaagent:/Applications/IntelliJ IDEA CE.app/Contents/lib/idea_rt.jar=59321:/Applications/IntelliJ IDEA CE.app/Contents/bin -Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 -classpath /Applications/IntelliJ IDEA CE.app/Contents/plugins/maven/lib/maven3/boot/plexus-classworlds.license:/Applications/IntelliJ IDEA CE.app/Contents/plugins/maven/lib/maven3/boot/plexus-classworlds-2.8.0.jar org.codehaus.classworlds.Launcher -Didea.version=2024.2.0.2 clean compile
[INFO] Scanning for projects...
[INFO] 
[INFO] --------------------< com.example.codegen:codegen >---------------------
[INFO] Building codegen 1.0-SNAPSHOT
[INFO]   from pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] --- clean:3.2.0:clean (default-clean) @ codegen ---
[INFO] Deleting /Users/gauravkabra/Desktop/codegen/target
[INFO] 
[INFO] --- resources:3.3.1:resources (default-resources) @ codegen ---
[INFO] Copying 2 resources from src/main/resources to target/classes
[INFO] 
[INFO] --- compiler:3.13.0:compile (default-compile) @ codegen ---
[INFO] Recompiling the module because of changed source code.
[INFO] Compiling 1 source file with javac [debug target 22] to target/classes
[INFO] 
[INFO] --- exec:3.1.0:java (run-codegen) @ codegen ---
Generated: /Users/gauravkabra/Desktop/codegen/target/generated-sources/com/gauravkabra/User.java
[INFO] 
[INFO] --- build-helper:3.5.0:add-source (add-generated) @ codegen ---
[INFO] Source directory: /Users/gauravkabra/Desktop/codegen/target/generated-sources added.
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  0.671 s
[INFO] Finished at: 2025-12-26T14:01:44+05:30
[INFO] ------------------------------------------------------------------------
```