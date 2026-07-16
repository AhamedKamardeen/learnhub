export const environment = {
  production: false,
  // Everything goes through the API Gateway - the frontend never talks to
  // user-service/course-service/enrollment-service directly.
  apiBaseUrl: 'http://localhost:8080'
};
