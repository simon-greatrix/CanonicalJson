package com.pippsford.json.exception;

import jakarta.json.JsonException;

/**
 * An exception thrown when trying to serialize a value which contains itself.
 *
 * @author Simon Greatrix on 27/02/2020.
 */
public class RecursiveValueException extends JsonException {

  private static final long serialVersionUID = 1L;


  /**
   * New instance with message.
   *
   * @param message the message
   */
  public RecursiveValueException(String message) {
    super(message);
  }

}
