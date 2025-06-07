package com.labpro.service.plugin;

import javafx.scene.Node; // <-- TAMBAHKAN IMPORT INI

public interface Plugin {

   public String getId();
   public String getName();
   public String getDescription();
   public String getVersion();
   public void initialize(PluginContext context);
   public void onLoad();
   public void onUnload();
   public boolean isEnabled();
   public Node getNode();
}