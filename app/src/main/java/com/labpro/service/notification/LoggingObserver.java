//package com.labpro.service.notification;
//
//import com.labpro.model.entity.Shipment;
//import com.labpro.model.enums.ShipmentStatus;
//import java.util.logging.Logger;
//
//public class LoggingObserver implements StatusObserver {
//
//    private Logger logger;
//
//    public LoggingObserver() {
//        this.logger = Logger.getLogger(LoggingObserver.class.getName());
//    }
//
//    public void onStatusChanged(Shipment shipment, ShipmentStatus oldStatus, ShipmentStatus newStatus) {
//        logger.info("Shipment " + shipment.getId() + " status changed from " + oldStatus + " to " + newStatus);
//    }
//}
