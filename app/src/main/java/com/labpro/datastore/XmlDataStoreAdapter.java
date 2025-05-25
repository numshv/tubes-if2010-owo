package com.labpro.datastore;

import java.util.List;
import javax.xml.bind.JAXBContext;

public class XmlDataStoreAdapter<T> implements DataStoreAdapter {

    private JAXBContext jaxbContext;
    private Class<T> entityClass;

    public XmlDataStoreAdapter() {
        // TODO: Implementasi konstruktor default
    }

    public read(String filePath) {
        // TODO: Implementasi metode ini
        return null;
    }

    public write(String filePath, List<T> data) {
        // TODO: Implementasi metode ini
        return null;
    }

    public getFormat() {
        // TODO: Implementasi metode ini
        return null;
    }

    public validateData(List<T> data) {
        // TODO: Implementasi metode ini
        return null;
    }
}
