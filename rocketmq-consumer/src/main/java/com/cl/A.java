package com.cl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ApplicationStartupAware;
import org.springframework.stereotype.Component;

@Component
public class A {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private ApplicationContextAware applicationContextAware;

    @Autowired
    private ApplicationStartupAware applicationStartupAware;


}
