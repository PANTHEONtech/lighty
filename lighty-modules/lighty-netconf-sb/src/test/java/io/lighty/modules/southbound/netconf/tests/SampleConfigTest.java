/*
 * Copyright (c) 2020 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package io.lighty.modules.southbound.netconf.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.lighty.core.controller.api.LightyController;
import io.lighty.core.controller.impl.LightyControllerBuilder;
import io.lighty.core.controller.impl.config.ControllerConfiguration;
import io.lighty.core.controller.impl.util.ControllerConfigUtils;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class SampleConfigTest {

    private static final long TIME_OUT = 30;

    @Test
    void loadTopLevelSingleNodeModelsFromJsonConfig() throws Exception {
        final LightyController lightyController = getLightyController("sampleConfigSingleNode.json");
        assertTrue(lightyController.start().get(TIME_OUT, TimeUnit.SECONDS));

        final int loadedModulesSize = lightyController.getServices().getDOMSchemaService().getGlobalContext()
            .getModuleStatements().size();
        assertTrue(lightyController.shutdown(TIME_OUT, TimeUnit.SECONDS));

        assertEquals(26, loadedModulesSize);
    }

    @Test
    void loadTopLevelClusterModelsFromJsonConfig() throws Exception {
        final LightyController lightyController = getLightyController("sampleConfigCluster.json");
        assertTrue(lightyController.start().get(TIME_OUT, TimeUnit.SECONDS));

        final int loadedModulesSize = lightyController.getServices().getDOMSchemaService().getGlobalContext()
            .getModuleStatements().size();
        assertTrue(lightyController.shutdown(TIME_OUT, TimeUnit.SECONDS));

        assertEquals(26, loadedModulesSize);
    }

    private LightyController getLightyController(final String resource) throws Exception {
        final URL sampleConfigUrl = SampleConfigTest.class.getClassLoader().getResource(resource);
        final ControllerConfiguration config = ControllerConfigUtils.getConfiguration(
                Files.newInputStream(Path.of(sampleConfigUrl.toURI())));

        return new LightyControllerBuilder().from(config).build();
    }
}
