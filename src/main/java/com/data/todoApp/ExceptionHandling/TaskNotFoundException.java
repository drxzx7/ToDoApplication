package com.data.todoApp.ExceptionHandling;

public class TaskNotFoundException extends RuntimeException{
					public TaskNotFoundException(String message){
							super(message);
					}
}
