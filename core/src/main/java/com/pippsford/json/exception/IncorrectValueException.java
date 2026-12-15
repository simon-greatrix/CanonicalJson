package com.pippsford.json.exception;

import jakarta.json.JsonException;
import java.io.Serial;

/**
 * An exception thrown when a patch "test" operation mismatches.
 *
 * @author Simon Greatrix on 27/02/2020.
 */
public class IncorrectValueException extends JsonException {

  @Serial
  private static final long serialVersionUID = 1L;


  /**
   * New instance with message.
   *
   * @param message the message
   */
  public IncorrectValueException(String message) {
    super(message);
  }

}
