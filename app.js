const form = document.getElementById('registrationForm');
const submitBtn = document.getElementById('submitBtn');
const formAlert = document.getElementById('formAlert');
const errorSummary = document.getElementById('errorSummary');

const fields = {
  firstName: document.getElementById('firstName'),
  lastName: document.getElementById('lastName'),
  email: document.getElementById('email'),
  phone: document.getElementById('phone'),
  age: document.getElementById('age'),
  password: document.getElementById('password'),
  confirmPassword: document.getElementById('confirmPassword'),
  country: document.getElementById('country'),
  state: document.getElementById('state'),
  city: document.getElementById('city'),
  terms: document.getElementById('terms')
};

const genderGroup = document.getElementById('genderGroup');
const strengthBar = document.getElementById('strengthBar');
const strengthLabel = document.getElementById('strengthLabel');

const disposableDomains = ['tempmail.com', 'mailinator.com', '10minutemail.com', 'guerrillamail.com'];

const locationData = {
  'United States': {
    code: '+1',
    states: {
      California: ['Los Angeles', 'San Francisco', 'San Diego'],
      Texas: ['Austin', 'Dallas', 'Houston'],
      NewYork: ['New York City', 'Buffalo', 'Rochester']
    }
  },
  India: {
    code: '+91',
    states: {
      Maharashtra: ['Mumbai', 'Pune', 'Nagpur'],
      Karnataka: ['Bengaluru', 'Mysuru', 'Mangalore'],
      Delhi: ['New Delhi', 'Dwarka', 'Rohini']
    }
  },
  'United Kingdom': {
    code: '+44',
    states: {
      England: ['London', 'Manchester', 'Bristol'],
      Scotland: ['Edinburgh', 'Glasgow', 'Aberdeen'],
      Wales: ['Cardiff', 'Swansea', 'Newport']
    }
  }
};

function setAlert(message, type) {
  if (!message) {
    formAlert.className = 'alert hidden';
    formAlert.textContent = '';
    return;
  }
  formAlert.className = `alert ${type}`;
  formAlert.textContent = message;
}

function setSummary(errors) {
  if (!errors.length) {
    errorSummary.className = 'summary hidden';
    errorSummary.textContent = '';
    return;
  }
  errorSummary.className = 'summary error';
  errorSummary.textContent = `Please fix: ${errors.join(' | ')}`;
}

function setFieldError(fieldName, message) {
  const field = fields[fieldName];
  const container = field?.closest('.field') || null;
  const error = document.querySelector(`.error[data-for="${fieldName}"]`);

  if (container) {
    container.classList.toggle('invalid', Boolean(message));
  }
  if (error) {
    error.textContent = message || '';
  }
}

function setGroupError(message) {
  const error = document.querySelector('.error[data-for="gender"]');
  if (error) {
    error.textContent = message || '';
  }
  genderGroup.classList.toggle('invalid', Boolean(message));
}

function validateEmail(value) {
  if (!value) return 'Email is required.';
  const basic = /^[^@\s]+@[^@\s]+\.[^@\s]+$/;
  if (!basic.test(value)) return 'Enter a valid email.';
  const domain = value.split('@')[1].toLowerCase();
  if (disposableDomains.includes(domain)) return 'Disposable email domains are not allowed.';
  return '';
}

function validatePhone(value) {
  if (!value) return 'Phone number is required.';
  const country = fields.country.value;
  if (country && locationData[country]) {
    const code = locationData[country].code;
    if (!value.trim().startsWith(code)) {
      return `Phone must start with ${code} for ${country}.`;
    }
  }
  const digits = value.replace(/\D/g, '');
  if (digits.length < 8) return 'Enter a valid phone number.';
  return '';
}

function validatePassword(value) {
  if (!value) return 'Password is required.';
  if (value.length < 8) return 'Use at least 8 characters.';
  return '';
}

function validateConfirmPassword(value) {
  if (!value) return 'Confirm your password.';
  if (value !== fields.password.value) return 'Passwords do not match.';
  return '';
}

function getPasswordStrength(value) {
  let score = 0;
  if (value.length >= 8) score += 1;
  if (/[A-Z]/.test(value)) score += 1;
  if (/[0-9]/.test(value)) score += 1;
  if (/[^A-Za-z0-9]/.test(value)) score += 1;

  if (score >= 3) return 'strong';
  if (score === 2) return 'medium';
  return 'weak';
}

function updateStrength() {
  const strength = getPasswordStrength(fields.password.value);
  strengthBar.parentElement.dataset.strength = strength;
  strengthLabel.textContent = strength.charAt(0).toUpperCase() + strength.slice(1);
}

function validateForm(showErrors = false) {
  const errors = [];

  const firstNameError = fields.firstName.value.trim() ? '' : 'First name is required.';
  const lastNameError = fields.lastName.value.trim() ? '' : 'Last name is required.';
  const emailError = validateEmail(fields.email.value.trim());
  const phoneError = validatePhone(fields.phone.value.trim());
  const passwordError = validatePassword(fields.password.value);
  const confirmError = validateConfirmPassword(fields.confirmPassword.value);

  const genderSelected = Array.from(form.querySelectorAll('input[name="gender"]')).some(input => input.checked);
  const genderError = genderSelected ? '' : 'Select at least one gender option.';

  const termsError = fields.terms.checked ? '' : 'You must accept the terms.';

  const errorMap = {
    firstName: firstNameError,
    lastName: lastNameError,
    email: emailError,
    phone: phoneError,
    password: passwordError,
    confirmPassword: confirmError,
    terms: termsError
  };

  Object.entries(errorMap).forEach(([key, message]) => {
    if (message) errors.push(message);
    if (showErrors) setFieldError(key, message);
  });

  if (showErrors) {
    setGroupError(genderError);
  }
  if (genderError) errors.push(genderError);

  const isValid = errors.length === 0;
  submitBtn.disabled = !isValid;

  return { isValid, errors, genderError };
}

function clearErrors() {
  Object.keys(fields).forEach(key => setFieldError(key, ''));
  setGroupError('');
  setSummary([]);
}

function populateCountries() {
  Object.keys(locationData).forEach(country => {
    const option = document.createElement('option');
    option.value = country;
    option.textContent = country;
    fields.country.appendChild(option);
  });
}

function populateStates(country) {
  fields.state.innerHTML = '<option value="">Select a state</option>';
  fields.city.innerHTML = '<option value="">Select a city</option>';
  fields.state.disabled = true;
  fields.city.disabled = true;

  if (!country || !locationData[country]) return;

  const states = Object.keys(locationData[country].states);
  states.forEach(state => {
    const option = document.createElement('option');
    option.value = state;
    option.textContent = state;
    fields.state.appendChild(option);
  });
  fields.state.disabled = false;
}

function populateCities(country, state) {
  fields.city.innerHTML = '<option value="">Select a city</option>';
  fields.city.disabled = true;

  if (!country || !state) return;
  const cities = locationData[country]?.states?.[state] || [];
  cities.forEach(city => {
    const option = document.createElement('option');
    option.value = city;
    option.textContent = city;
    fields.city.appendChild(option);
  });
  fields.city.disabled = cities.length === 0;
}

populateCountries();
updateStrength();
validateForm();

Object.values(fields).forEach(field => {
  field.addEventListener('input', () => {
    setAlert('', '');
    setSummary([]);
    if (field.id === 'password') {
      updateStrength();
    }
    validateForm(true);
  });

  field.addEventListener('change', () => {
    if (field.id === 'country') {
      populateStates(fields.country.value);
    }
    if (field.id === 'state') {
      populateCities(fields.country.value, fields.state.value);
    }
    validateForm(true);
  });
});

form.addEventListener('submit', event => {
  event.preventDefault();
  const { isValid, errors } = validateForm(true);

  setSummary(errors);

  if (!isValid) {
    setAlert('Please correct the errors below.', 'error');
    return;
  }

  form.reset();
  populateStates('');
  updateStrength();
  clearErrors();
  setAlert('Registration Successful! Your profile has been submitted successfully.', 'success');
  validateForm();
});
