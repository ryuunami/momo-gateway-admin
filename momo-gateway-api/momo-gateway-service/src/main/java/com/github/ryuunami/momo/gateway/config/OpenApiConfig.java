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

package com.github.ryuunami.momo.gateway.config;

import io.swagger.v3.oas.annotations.ExternalDocumentation;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.*;

/**
 * swagger配置
 *
 * @author bo.liu
 * @since 2023/11/1 13:50
 * @return
 */
@OpenAPIDefinition(info = @Info(title = "数据转换网关-网关API",
        description = "数据转换网关-网关API", version = "v1", license = @License(name = "Apache 2.0", url = "https://www.apache.org/licenses/LICENSE-2.0"))
        , externalDocs = @ExternalDocumentation(description = "参考文档", url = "https://www.apache.org/licenses/")
        , security = @SecurityRequirement(name = "gateway"))
@SecurityScheme(name = "gateway", type = SecuritySchemeType.OAUTH2, bearerFormat = "JWT"
        , scheme = "bearer", in = SecuritySchemeIn.HEADER,
        flows = @OAuthFlows(password = @OAuthFlow(
                tokenUrl = "${springdoc.oAuthFlow.tokenUrl}",
                scopes = {
                        @OAuthScope(name = "read", description = "read")}
        )))
public class OpenApiConfig {
}