package com.pippsford.json.exception;

import jakarta.json.JsonException;
import java.io.Serial;

/**
 * Exception thrown when a digest test in a patch fails.
 *
 * @author Simon Greatrix on 27/02/2020.
 */
public class IncorrectDigestException extends JsonException {

  @Serial
  private static final long serialVersionUID = 1L;


  /**
   * New instance with message.
   *
   * @param message the message
   */
  public IncorrectDigestException(String message) {
    super(message);
  }

}
