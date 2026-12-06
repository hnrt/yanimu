package com.hideakin.yanimu.maven;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import com.hideakin.yanimu.maven.util.Artifact;
import com.hideakin.yanimu.maven.util.DependencyMap;
import com.hideakin.yanimu.maven.util.LocalRepository;
import com.hideakin.yanimu.maven.util.PluginMap;
import com.hideakin.yanimu.maven.util.PropertyMap;
import com.hideakin.yanimu.maven.util.RemoteRepository;
import com.hideakin.yanimu.maven.util.Repository;
import com.hideakin.yanimu.maven.util.RepositoryMap;
import com.hideakin.yanimu.maven.util.SimpleArtifact;
import com.hideakin.yanimu.xml.Document;
import com.hideakin.yanimu.xml.Element;

/**
 * A project object model (POM) document object.
 */
public class PomDocument extends Document implements Artifact {

	private static class CustomPropertyMap extends PropertyMap {

		private static final long serialVersionUID = -4119949470604349513L;

		public CustomPropertyMap(Path path) {
			super();
			initialize(path);
		}

		public CustomPropertyMap(Element element) {
			super(element);
			Document document = this.element.document();
			initialize(document != null ? document.path() : null);
		}

		private void initialize(Path path) {
			rawPut("project.packaging", "jar");
			if (path != null) {
				String basedir =  path.toAbsolutePath().getParent().toString();
				rawPut("project.basedir", basedir);
			} else {
				rawPut("project.basedir", ".");
			}
			rawPut("project.build.directory", "target/");
			rawPut("project.build.outputDirectory", "target/classes");
			rawPut("project.build.testOutputDirectory", "target/test-classes");
			rawPut("project.build.sourceDirectory", "src/main/java");
			rawPut("project.build.testSourceDirectory", "src/test/java");
			rawPut("project.build.resources", "src/main/resources");
			rawPut("project.build.testResources", "src/test/resources");
			rawPut("project.build.finalName", "${project.artifactId}-${project.version}");
			rawPut("settings.localRepository", "${user.home}/.m2/repository");
		}

	}

	public static PomDocument of(Path path) {
		return new PomDocument(path);
	}

	public static PomDocument of(String groupId, String artifactId, String version) {
		return new PomDocument(groupId, artifactId, version);
	}

	private String _modelVersion;
	private String _groupId;
	private String _artifactId;
	private String _version;
	private PropertyMap _properties;
	private PluginMap _pluginManagement = new PluginMap();
	private PluginMap _plugins = new PluginMap();
	private DependencyMap _dependencyManagement = new DependencyMap();
	private DependencyMap _dependencies = new DependencyMap();
	private RepositoryMap _repositories = new RepositoryMap();
	private RepositoryMap _pluginRepositories = new RepositoryMap();

	private PomDocument(Path path) {
		super(path);
		_properties = new CustomPropertyMap(_path);
	}

	private PomDocument(String groupId, String artifactId, String version) {
		super(LocalRepository.pathOfPom(groupId, artifactId, version));
		_groupId = groupId;
		_artifactId = artifactId;
		_version = version;
		_properties = new CustomPropertyMap(_path);
	}

	public String modelVersion() {
		return _modelVersion;
	}

	@Override
	public String groupId() {
		return _groupId;
	}

	@Override
	public String artifactId() {
		return _artifactId;
	}

	@Override
	public String version() {
		return _version;
	}

	@Override
	public String ga() {
		String g = groupId();
		String a = artifactId();
		return SimpleArtifact.ga(g, a);
	}

	public PropertyMap properties() {
		return _properties;
	}

	public String property(String key) {
		return _properties.get(key);
	}

	public void setProperty(String key, String value) {
		_properties.put(key, value);
	}

	/**
	 * Replaces entity references, character references, and property references in the given String
	 * with their corresponding replacement text.
	 * <p>
	 * An entity reference is a portion of text that begins with "&amp;", is followed by an entity name, and ends with ";".
	 * Both predefined entities and entities declared in the document type definition (DTD) are supported.
	 * Each entity reference is replaced with the text associated with its entity name.
	 * <p>
	 * A character reference is a portion of text that begins with "&amp;",
	 * is followed by a decimal or "x"-prepended hexadecimal code point, and ends with ";".
	 * It is replaced with the character represented by the code point.
	 * <p>
	 * A property reference is a portion of text that begins with "${", is followed by a property name, and ends with "}".
	 * It is replaced with the corresponding property value defined in the properties element.
	 * <p>
	 * The replacement process is repeated while the resulting String still contains any reference,
	 * up to a maximum of ten iterations.
	 * This prevents infinite expansion in cases where references expand into new references.
	 * @param source the input String containing entity, character, or property references
	 * @return the fully expanded String, or a partially expanded String if the iteration limit is reached
	 */
	@Override
	public String translate(String source) {
		if (source == null) {
			return null;
		}
		String last = source;
		StringBuilder output = new StringBuilder();
		for (int attempts = 0; attempts < MAX_TRANSLATION_ITERATIONS; attempts++) {
			boolean changed1 = _entities.translate(last, output);
			if (changed1) {
				last = output.toString();
			}
			output.setLength(0);
			boolean changed2 = _properties.translate(last, output);
			if (changed2) {
				last = output.toString();
			} else if (!changed1) {
				break;
			}
			output.setLength(0);
		}
		return last;
	}

	public PluginMap pluginManagement() {
		return _pluginManagement;
	}

	public PluginMap plugins() {
		return _plugins;
	}

	public DependencyMap dependencyManagement() {
		return _dependencyManagement;
	}

	public DependencyMap dependencies() {
		return _dependencies;
	}
	
	public RepositoryMap repositories() {
		return _repositories;
	}
	
	public RepositoryMap pluginRepositories() {
		return _pluginRepositories;
	}

	@Override
	protected void onLoaded() {
		if (_root == null) {
			return;
		}
		Map<String, Consumer<Element>> map = new HashMap<>();
		map.put("modelVersion", e -> _modelVersion = e.innerText());
		map.put("groupId", e -> _groupId = e.innerText());
		map.put("artifactId", e -> _artifactId = e.innerText());
		map.put("version", e -> _version = e.innerText());
		map.put("properties", e -> _properties = new CustomPropertyMap(e));
		map.put("build", e -> {
			_pluginManagement = new PluginMap(e.getElement("/pluginManagement/plugins"));
			_plugins = new PluginMap(e.getElement("/plugins"));
		});
		map.put("repositories", e -> _repositories = new RepositoryMap(e, e.getElements("/repository")));
		map.put("pluginRepositories", e -> _pluginRepositories = new RepositoryMap(e, e.getElements("/pluginRepository")));
		map.put("dependencies", e -> _dependencies = new DependencyMap(e));
		for (Element e : _root.getElements("/*")) {
			Consumer<Element> c = map.get(e.name);
			if (c != null) {
				c.accept(e);
			}
		}
		_dependencyManagement = new DependencyMap(_root.getElement("/dependencyManagement/dependencies"), _repositories, x -> _properties.translate(x));
	}

	public void load(RepositoryMap repositories) throws IOException {
		for (Repository repository : repositories.values()) {
			try {
				load(repository.url());
				return;
			} catch (Exception e) {
			}
		}
		if (!repositories.containsUrl(RemoteRepository.CENTRAL_URL_1)
				&& !repositories.containsUrl(RemoteRepository.CENTRAL_URL_2)) {
			try {
				load(RemoteRepository.CENTRAL_URL);
				return;
			} catch (Exception e) {
			}
		}
		throw new IOException("Failed to download.");
	}

	public void load(String baseUrl) throws IOException, InterruptedException {
		String url = RemoteRepository.urlOfPom(baseUrl, _groupId, _artifactId, _version);
		byte[] content = RemoteRepository.download(url);
		load(content);
		try {
			Path directory = _path.getParent();
			if (!Files.exists(directory)) {
				Files.createDirectories(directory);
			}
			Files.write(_path, content);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private static final String PROPERTY_REFERENCE_PATTERN = "^\\$\\{[^${}]*\\}$";

	public String referencingPropertyKey(String value) {
		if (value.matches(PROPERTY_REFERENCE_PATTERN)) {
			String key;
			do {
				key = value.substring(2, value.length() - 1);
				value = property(key);
				if (value == null) {
					break;
				}
			} while(value.matches(PROPERTY_REFERENCE_PATTERN));
			return key;
		} else {
			return null;
		}
	}

}
