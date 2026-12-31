package io.github.wesleyfebarretos.urlshortener.idgenerator.integration.http;

import io.github.wesleyfebarretos.urlshortener.idgenerator.integration.ContainersConfig;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Import(ContainersConfig.class)
public class HttpBaseIntegrationTest {}
