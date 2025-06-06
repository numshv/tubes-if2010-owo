package com.labpro.service.plugin;

import java.util.List;
   
import javafx.scene.Node;   

public interface AnalyticsPlugin extends Plugin {

    List<Node> getAnalyticsWidgets(PluginContext context);

}