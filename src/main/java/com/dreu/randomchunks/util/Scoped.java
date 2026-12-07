package com.dreu.randomchunks.util;

import java.util.function.Supplier;

public class Scoped<T> {
  private T value;

  public T get() {
    return value;
  }

  public T swap(T next) {
    T previous = value;
    value = next;
    return previous;
  }

  public T take() {
    return swap(null);
  }

  public <R> R with(T next, Supplier<R> call) {
    T previous = swap(next);
    try {
      return call.get();
    } finally {
      swap(previous);
    }
  }
}
