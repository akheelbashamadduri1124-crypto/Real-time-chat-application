package com.chatapp.exception;

public class DuplicateUserException extends RuntimeException {
	
	private static final long serialVersionUID = 1l ;
	
	public DuplicateUserException(String message) {
		super(message);
	}

}
