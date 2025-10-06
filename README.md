# SQS to Email Lambda (Spring Boot, Java 21)

AWS Lambda function (Java 21 + Spring Boot) that consumes SQS events, renders an HTML email body using Apache Velocity, and sends the email via Amazon SES.

## Features
- Handles AWS SQS event batch input
- Each SQS message must contain an `email` event JSON body (see format below)
- Renders HTML email using Velocity template (default or ad-hoc provided in the message)
- Sends email via Amazon SES (AWS SDK v2)
- Robust logging (CloudWatch via standard output)
- Gracefully skips invalid messages without failing the entire batch (no retries for malformed payloads)
- >80% test coverage enforced by JaCoCo

## SQS Event Message Body Format
```json
{
  "type": "email",
  "target": {
    "recipients": ["user1@example.com", "user2@example.com"],
    "copy": ["cc1@example.com"],
    "subject": "Subject line"
  },
  "properties": [
    {"Key1": "Value1"},
    {"Key2": "Value2"}
  ],
  "body": "Optional raw body (unused if template provided)",
  "template": "Optional ad-hoc Velocity template"
}
```

## Default Velocity Template
```
<h1>$subject</h1>
<ul>
#foreach( $item in $properties )
<li>$item</li>
#end
</ul>
```
If `template` is provided in the message, that ad-hoc template is used instead. Available context variables:
- `subject` (String)
- `properties` (List<String> in format `key: value`)

## Build & Test
Requirements: Java 21, Maven 3.9+

### Linux / Windows 11 (PowerShell or CMD)
```
mvn clean verify
```
This produces a shaded deployment artifact at:
```
./target/sqs-to-email-lambda-spring-lambda.jar
```

### Run Unit Tests Only
```
mvn -DskipITs test
```

### View Coverage Report
Open `target/site/jacoco/index.html` in a browser.

## Deploy to AWS Lambda
1. Ensure an SES verified identity for the sender email (`EMAIL_SOURCE` env var) or verified domain.
2. Create an IAM role with:
   - `ses:SendEmail`, `ses:SendRawEmail`
   - `sqs:ReceiveMessage`, `sqs:DeleteMessage`, `sqs:GetQueueAttributes`
   - CloudWatch Logs permissions (`logs:CreateLogGroup`, `logs:CreateLogStream`, `logs:PutLogEvents`)
3. Create the Lambda function:
   - Runtime: `java21`
   - Architecture: `x86_64` or `arm64`
   - Handler: `com.example.lambda.handler.SQSEmailLambdaHandler::handleRequest`
   - Memory: 512 MB (adjust as needed)
   - Timeout: 30 seconds
4. Upload `target/sqs-to-email-lambda-spring-lambda.jar`.
5. Set Environment Variables (optional):
   - `AWS_REGION` (if not automatically provided)
   - `EMAIL_SOURCE` (fallback sender; otherwise first recipient is used)
6. Configure an SQS trigger for the function.
7. Deploy.

## Local Payload Example (for manual invocation test)
```
aws lambda invoke \
  --function-name MyEmailLambda \
  --payload '{"Records":[{"body":"{\\"type\\":\\"email\\",\\"target\\":{\\"recipients\\":[\\"a@example.com\\"],\\"subject\\":\\"Hi\\"},\\"properties\\":[{\\"K1\\":\\"V1\\"}]}"}]}' \
  response.json
```

## Error Handling
- Invalid JSON or missing required fields -> Logged at ERROR, message skipped.
- Template rendering failure for ad-hoc template -> falls back to default template.
- Exceptions never bubble up to fail batch (prevents unnecessary DLQ retries for malformed messages).

## Extending
- Add additional placeholders by enriching `VelocityContext` in `EmailTemplateService`.
- Add structured metrics via CloudWatch EMF or embedded metrics format.

## Development Notes
- Spring context initialized once per container reuse (static bootstrap) to keep warm start cost low.
- Minimal bean set to reduce cold start footprint.

## Windows 11 Specific Notes
If using Command Prompt (cmd.exe):
```
set JAVA_HOME=C:\\path\\to\\jdk-21
mvn clean verify
```
PowerShell equivalent:
```
$env:JAVA_HOME="C:\\path\\to\\jdk-21"
mvn clean verify
```

## Linux Specific Notes
```
export JAVA_HOME=/usr/lib/jvm/jdk-21
export PATH="$JAVA_HOME/bin:$PATH"
mvn clean verify
```

## License
Internal / Example project (add appropriate license if distributing).
