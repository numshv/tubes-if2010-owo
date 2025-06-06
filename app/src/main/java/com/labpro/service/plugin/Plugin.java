package com.labpro.service.plugin;

public interface Plugin {

    String getName();

    String getDescription();

    void onLoad(PluginContext context);
}