package com.hideakin.yanimu.maven;

import static com.hideakin.yanimu.util.TestHelper.finish;
import static com.hideakin.yanimu.util.TestHelper.start;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.hideakin.yanimu.maven.util.PropertyMap;

import static com.hideakin.yanimu.util.TestHelper.print;

public class PropertyMapTest {

	@BeforeAll
	static void initAll() {
		start(PomDocumentTest.class);
	}

	@AfterAll
	static void tearDownAll() {
		finish(PomDocumentTest.class);
	}

	@BeforeEach
    void beforeEach(TestInfo info) {
		start(info);
    }

	@AfterEach
	void afterEach(TestInfo info) {
		finish(info);
	}

	@Test
	void test001() {
		PropertyMap pm = new PropertyMap();
		pm.put("XYZZY", "quux");
		String s = pm.translate("${XYZZY}");
		print("translate(\"${XYZZY}\")=%s", s);
		assertEquals(s, "quux");
	}

	@Test
	void test002() {
		PropertyMap pm = new PropertyMap();
		String s = pm.translate("${JAVA_HOME}");
		print("translate(\"${JAVA_HOME}\")=%s", s);
		assertEquals(s, "${JAVA_HOME}");
	}

	@Test
	void test003() {
		PropertyMap pm = new PropertyMap();
		String s = pm.translate("${java.home}");
		print("translate(\"${java.home}\")=%s", s);
		assertEquals(s, System.getProperty("java.home"));
	}

	@Test
	void test004() {
		PropertyMap pm = new PropertyMap();
		String s = pm.translate("${env.JAVA_HOME}");
		print("translate(\"${env.JAVA_HOME}\")=%s", s);
		assertEquals(s, System.getenv("JAVA_HOME"));
	}

}
