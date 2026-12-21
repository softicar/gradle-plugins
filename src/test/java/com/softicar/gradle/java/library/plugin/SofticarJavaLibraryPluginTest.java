package com.softicar.gradle.java.library.plugin;

import com.softicar.gradle.AbstractGradlePluginTest;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.jar.Attributes;
import java.util.jar.JarFile;
import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.GradleRunner;
import org.gradle.util.GradleVersion;
import org.junit.Before;
import org.junit.Test;

public class SofticarJavaLibraryPluginTest extends AbstractGradlePluginTest {

	@Before
	public void setup() {

		appendToFile("build.gradle", """
				plugins {
					id 'com.softicar.gradle.java.library'
				}
				group = 'com.example'
				version = '1.2.3'
				""");
		appendToFile("settings.gradle", """
				rootProject.name = 'foo'
				""");
	}

	@Test
	public void test() {

		File sourceFolder = mkdirs("src/main/java");
		appendToFile(new File(sourceFolder, "Test.java"), """
				public class Test {
					public static void main(String[] args) {}
				}
				""");

		BuildResult result = GradleRunner//
			.create()
			.withProjectDir(testProjectDir.getRoot())
			.withArguments("--warning-mode=all", "clean", "build")
			.withPluginClasspath()
			.build();

		assertNoDeprecations(result.getOutput());
		File jarFile = new File(testProjectDir.getRoot(), "build/libs/foo-1.2.3.jar");
		assertTrue(jarFile.exists());

		Attributes attributes = readManifestAttributes(jarFile);
		assertEquals("foo", attributes.getValue("Implementation-Title"));
		assertEquals("1.2.3", attributes.getValue("Implementation-Version"));
		assertEquals(System.getProperty("user.name"), attributes.getValue("Built-By"));
		assertEquals(System.getProperty("java.version"), attributes.getValue("Built-JDK"));
		assertEquals(GradleVersion.current().getVersion(), attributes.getValue("Built-Gradle"));
	}

	private Attributes readManifestAttributes(File jarFile) {

		try (JarFile jar = new JarFile(jarFile)) {
			return jar.getManifest().getMainAttributes();
		} catch (IOException exception) {
			throw new UncheckedIOException(exception);
		}
	}
}
