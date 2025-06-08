
package com.labpro.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Dimension3D {

    private double length;
    private double width;
    private double height;

    public Dimension3D() {
        // This allows Jackson to create an initial object
    }

    public Dimension3D(double length, double width, double height) {
        if (length <= 0 || width <= 0 || height <= 0) {
            throw new IllegalArgumentException("length, width, and height must be greater than zero");
        }
        this.length = length;
        this.width = width;
        this.height = height;
    }

    public double getLength() {
        return this.length;
    }

    public void setLength(double length) {
        this.length = length;
    }

    public double getWidth() {
        return this.width;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public double getHeight() {
        return this.height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    @JsonIgnore
    public double getVolume() {
        return this.height * this.width * this.length;
    }

    public String toString() {
        return "Dimension3D{" +
				"length=" + this.length +
				", width=" + this.width +
				", height=" + this.height +
				", volume=" + getVolume() +
				'}';
    }
}
