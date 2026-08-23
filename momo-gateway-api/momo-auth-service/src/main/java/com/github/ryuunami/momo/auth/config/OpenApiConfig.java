/*
 *
 *  * Copyright 2019-2020 the original author or authors.
 *  *
 *  * Licensed under the Apache License, Version 2.0 (the "License");
 *  * you may not use this file except in compliance with the License.
 *  * You may obtain a copy of the License at
 *  *
 *  *      https://www.apache.org/licenses/LICENSE-2.0
 *  *
 *  * Unless required by applicable law or agreed to in writing, software
 *  * distributed under the License is distributed on an "AS IS" BASIS,
 *  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  * See the License for the specific language governing permissions and
 *  * limitations under the License.
 *
 */

package com.github.ryuunami.momo.auth.config;

import io.swagger.v3.oas.annotations.ExternalDocumentation;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.*;

/**
 * OpenApi - swagger配置
 *
 * @author ryuunami
 */
@OpenAPIDefinition(info = @Info(title = "网关-系统管理模块",
        description = "网关-系统管理模块", version = "v1", license = @License(name = "Apache 2.0", url = "https://www.apache.org/licenses/LICENSE-2.0"))
        , externalDocs = @ExternalDocumentation(description = "参考文档", url = "https://www.apache.org/licenses/")
        , security = @SecurityRequirement(name = "sys"))
@SecurityScheme(name = "sys", type = SecuritySchemeType.OAUTH2, bearerFormat = "JWT"
        , scheme = "bearer", in = SecuritySchemeIn.HEADER,
        flows = @OAuthFlows(password = @OAuthFlow(
                tokenUrl = "${springdoc.token-url}",
                scopes = {
                        @OAuthScope(name = "read", description = "reade scope"),
                        @OAuthScope(name = "write", description = "write scope")
                }
        )))
public class OpenApiConfig {
}