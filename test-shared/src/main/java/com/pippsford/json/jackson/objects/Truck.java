package com.pippsford.json.jackson.objects;

import java.util.Objects;

import com.pippsford.json.CJObject;

/**
 * @author Simon Greatrix on 2020-01-07.
 */
public class Truck extends Vehicle {

  private CJObject documents;

  private double payloadCapacity;


  public Truck(String make, String model, double payloadCapacity) {
    super(make, model);
    this.payloadCapacity = payloadCapacity;
  }


  public Truck() {
    // do nothing
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Truck truck)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }

    if (Double.compare(truck.payloadCapacity, payloadCapacity) != 0) {
      return false;
    }
    return Objects.equals(documents, truck.documents);
  }


  public CJObject getDocuments() {
    return documents;
  }


  public double getPayloadCapacity() {
    return payloadCapacity;
  }


  @Override
  public int hashCode() {
    int result = super.hashCode();
    result = 31 * result + (documents != null ? documents.hashCode() : 0);
    result = 31 * result + Double.hashCode(payloadCapacity);
    return result;
  }


  public void setDocuments(CJObject documents) {
    this.documents = documents;
  }


  public void setPayloadCapacity(double payloadCapacity) {
    this.payloadCapacity = payloadCapacity;
  }

}
