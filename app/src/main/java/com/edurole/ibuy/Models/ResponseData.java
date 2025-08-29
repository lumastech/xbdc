package com.edurole.ibuy.Models;

import java.util.List;

public class ResponseData<T> {
    public String message;
    public List<String> errors;
    public boolean success;
    public T data;
}
