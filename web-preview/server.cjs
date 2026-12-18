const http = require('http');

const PORT = 3000;
const HOST = '0.0.0.0';

const html = `<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <title>Reddit SafeSearch Patches</title>
</head>
<body style="font-family: system-ui, sans-serif; max-width: 640px; margin: 3rem auto; padding: 0 1rem; line-height: 1.5;">
  <h1>Reddit SafeSearch Patches</h1>
  <p>Morphe patch bundle for <code>com.reddit.frontpage</code> (target <code>2026.50.0</code>).</p>
  <p>This minimal stub satisfies the AI Studio port-3000 container. Build the patch bundle with <code>./gradlew :patches:buildAndroid</code> or push a Conventional Commit to trigger <code>release.yml</code>.</p>
</body>
</html>
`;

http
  .createServer((_req, res) => {
    res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8' });
    res.end(html);
  })
  .listen(PORT, HOST, () => {
    console.log(`AI Studio stub listening on http://${HOST}:${PORT}`);
  });
