package com.softicar.gradle;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.java.archives.Attributes;
import org.gradle.api.plugins.JavaPluginExtension;
import org.gradle.api.tasks.TaskProvider;
import org.gradle.api.tasks.bundling.Jar;

public abstract class AbstractSofticarProjectPlugin implements Plugin<Project> {

	protected void requirePlugin(Project project, String pluginId) {

		if (!project.getPluginManager().hasPlugin(pluginId)) {
			throw new RuntimeException("%s requires plugin '%s'".formatted(getClass().getSimpleName(), pluginId));
		}
	}

	/**
	 * Adds the title and version of the project, and details about the build
	 * environment, to the manifest of the given {@link Jar} task.
	 * <p>
	 * The attributes are set when the task is configured, so that the task
	 * does not need its {@link Project} at execution time. The version is
	 * resolved lazily, since build scripts may set it after applying plugins.
	 */
	protected void applyManifest(TaskProvider<Jar> jarTaskProvider) {

		jarTaskProvider.configure(jarTask -> {
			Project project = jarTask.getProject();
			Attributes attributes = jarTask.getManifest().getAttributes();
			attributes.put("Implementation-Title", project.getName());
			attributes.put("Implementation-Version", project.getProviders().provider(() -> project.getVersion().toString()));
			attributes.put("Built-By", System.getProperty("user.name"));
			attributes.put("Built-JDK", System.getProperty("java.version"));
			attributes.put("Built-Gradle", project.getGradle().getGradleVersion());
		});
	}

	protected JavaPluginExtension JavaPluginExtension(Project project) {

		return project.getExtensions().getByType(JavaPluginExtension.class);
	}
}
