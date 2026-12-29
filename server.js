import express from 'express';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const webDir = path.join(__dirname, 'cloud', 'web');
const port = Number.parseInt(process.env.PORT || '3000', 10);
const host = '0.0.0.0';

const app = express();

app.disable('x-powered-by');
app.use(express.json({ limit: '16kb' }));

const defaultChatId = process.env.TELEGRAM_CHAT_ID || '@gamexoschat';
const validChatId = (id) =>
  typeof id === 'string' && (/^@[A-Za-z0-9_]{5,32}$/.test(id) || /^-?[0-9]{5,20}$/.test(id));

app.get('/api/announce/status', (_req, res) => {
  res.json({
    configured: Boolean(process.env.TELEGRAM_BOT_TOKEN),
    chatId: validChatId(defaultChatId) ? defaultChatId : '@gamexoschat',
  });
});

app.post('/api/announce', async (req, res) => {
  const token = process.env.TELEGRAM_BOT_TOKEN;
  if (!token) {
    return res.status(503).json({
      error: 'TELEGRAM_BOT_TOKEN is not set in the server environment.',
    });
  }

  const chatId = validChatId(defaultChatId) ? defaultChatId : '@gamexoschat';
  const text = typeof req.body?.text === 'string' ? req.body.text.trim() : '';
  if (!text || text.length > 4096) {
    return res.status(400).json({
      error: 'Announcement message must be between 1 and 4096 characters.',
    });
  }

  try {
    const response = await fetch(`https://api.telegram.org/bot${token}/sendMessage`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        chat_id: chatId,
        text,
        disable_web_page_preview: false,
      }),
    });
    const data = await response.json().catch(() => null);
    if (!response.ok || !data?.ok) {
      return res.status(502).json({
        error: data?.description || `Telegram API returned HTTP ${response.status}`,
      });
    }
    return res.json({
      ok: true,
      chatId,
      messageId: data.result?.message_id ?? null,
    });
  } catch (err) {
    return res.status(502).json({
      error: err instanceof Error ? err.message : 'Failed to reach Telegram API.',
    });
  }
});

app.use(
  express.static(webDir, {
    index: 'index.html',
    extensions: ['html'],
    setHeaders(res, filePath) {
      if (filePath.endsWith('.mjs')) {
        res.setHeader('Content-Type', 'text/javascript; charset=utf-8');
      }
    },
  })
);

app.use((req, res, next) => {
  if (req.method !== 'GET' && req.method !== 'HEAD') {
    return next();
  }
  if (path.extname(req.path)) {
    return res.status(404).end();
  }
  res.sendFile(path.join(webDir, 'index.html'));
});

app.listen(port, host, () => {
  console.log(`NightX Cloud server listening on http://${host}:${port}`);
});
