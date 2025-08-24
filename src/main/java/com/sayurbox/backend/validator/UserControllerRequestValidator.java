package com.sayurbox.backend.validator;

import com.sayurbox.backend.util.Constants;
import com.sayurbox.backend.util.Utilities;
import org.springframework.stereotype.Component;

@Component
public class UserControllerRequestValidator {
	public boolean validateUser(String email) {
		return email != null && Utilities.isValidEmail(email) && email.endsWith(Constants.VALID_EMAIL_SUFFIX);
	}
}
