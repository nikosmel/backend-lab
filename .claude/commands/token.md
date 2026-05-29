Generate a one-liner curl command to get a Keycloak access token for the backend-lab project.

If the user provided a username as an argument, use it. Otherwise default to `nikos`.

The command should:
1. Call Keycloak at http://localhost:8180/realms/backend-lab/protocol/openid-connect/token
2. Use grant_type=password, client_id=quarkus-lab
3. Use the provided username and prompt for the password as YOUR_PASSWORD placeholder
4. Pipe through jq to extract just the access_token

Output the curl command ready to copy-paste. Remind the user to replace YOUR_PASSWORD.
