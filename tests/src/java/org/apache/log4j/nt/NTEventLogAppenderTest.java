/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.log4j.nt;
import junit.framework.TestCase;
import org.apache.log4j.Logger;
import org.apache.log4j.LogManager;
import org.apache.log4j.PropertyConfigurator;
import org.apache.log4j.xml.DOMConfigurator;

import java.io.StringReader;
import java.net.URL;
import java.util.Properties;


/**
 *
 * NTEventLogAppender tests.
 *
 * <p>NTEventLogAppender loaded NTEventLogAppender*.dll with
 * System.loadLibrary from its static initializer, so any configuration
 * naming it could make the JVM load a planted DLL found on the Windows
 * DLL search path (sonatype-2010-0053, DLL preloading).  The appender
 * has been removed; these tests check that it can no longer be loaded
 * or configured.
 */
public class NTEventLogAppenderTest extends TestCase {

  private static final String APPENDER_CLASS =
          "org.apache.log4j.nt.NTEventLogAppender";

  private static final String APPENDER_RESOURCE =
          "/org/apache/log4j/nt/NTEventLogAppender.class";

  public NTEventLogAppenderTest(final String name) {
    super(name);
  }

  /**
   *   Clean up configuration after each test.
   */
  public void tearDown() {
    LogManager.resetConfiguration();
  }

  /**
   *   The appender class is not shipped with log4j.
   */
  public void testClassFileAbsent() {
    URL resource = Logger.class.getResource(APPENDER_RESOURCE);
    assertNull("NTEventLogAppender.class must not be shipped", resource);
    assertNull(NTEventLogAppenderTest.class.getResourceAsStream(APPENDER_RESOURCE));
  }

  /**
   *   Loading the appender by name fails before any native library
   *   could be loaded.
   */
  public void testClassNotLoadable() {
    try {
      Class.forName(APPENDER_CLASS);
      fail("NTEventLogAppender must not be loadable");
    } catch (ClassNotFoundException ex) {
      // expected
    }
  }

  /**
   *   A properties configuration naming the appender (the way the DLL
   *   would have been loaded) yields no appender.
   */
  public void testPropertyConfiguratorCannotCreateAppender() {
    Properties props = new Properties();
    props.put("log4j.rootLogger", "DEBUG, NT, CONTROL");
    props.put("log4j.appender.NT", APPENDER_CLASS);
    props.put("log4j.appender.NT.Source", "log4j-test");
    props.put("log4j.appender.NT.layout", "org.apache.log4j.SimpleLayout");
    props.put("log4j.appender.CONTROL", "org.apache.log4j.varia.NullAppender");
    PropertyConfigurator.configure(props);

    Logger root = Logger.getRootLogger();
    assertNotNull("configuration was not applied", root.getAppender("CONTROL"));
    assertNull(root.getAppender("NT"));
    root.debug("Message after NTEventLogAppender configuration");
  }

  /**
   *   An XML configuration naming the appender yields no appender.
   */
  public void testDOMConfiguratorCannotCreateAppender() throws Exception {
    String config =
      "<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\n"
      + "<!DOCTYPE log4j:configuration SYSTEM \"log4j.dtd\">\n"
      + "<log4j:configuration xmlns:log4j=\"http://jakarta.apache.org/log4j/\">\n"
      + "  <appender name=\"NT\" class=\"" + APPENDER_CLASS + "\">\n"
      + "    <param name=\"Source\" value=\"log4j-test\"/>\n"
      + "    <layout class=\"org.apache.log4j.SimpleLayout\"/>\n"
      + "  </appender>\n"
      + "  <appender name=\"CONTROL\" class=\"org.apache.log4j.varia.NullAppender\"/>\n"
      + "  <root>\n"
      + "    <level value=\"debug\"/>\n"
      + "    <appender-ref ref=\"NT\"/>\n"
      + "    <appender-ref ref=\"CONTROL\"/>\n"
      + "  </root>\n"
      + "</log4j:configuration>\n";
    new DOMConfigurator().doConfigure(new StringReader(config),
            LogManager.getLoggerRepository());

    Logger root = Logger.getRootLogger();
    assertNotNull("configuration was not applied", root.getAppender("CONTROL"));
    assertNull(root.getAppender("NT"));
    root.debug("Message after NTEventLogAppender configuration");
  }
}
