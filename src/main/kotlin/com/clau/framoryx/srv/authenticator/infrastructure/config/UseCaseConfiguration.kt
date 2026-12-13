package com.clau.framoryx.srv.authenticator.infrastructure.config

import com.clau.framoryx.srv.authenticator.application.annotation.UseCase
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.FilterType

@Configuration
@ComponentScan(
    basePackages = ["com.clau.framoryx.srv.authenticator.application"],
    includeFilters = [ComponentScan.Filter(type = FilterType.ANNOTATION, classes = [UseCase::class])],
    useDefaultFilters = false,
)
class UseCaseConfiguration
