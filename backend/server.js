require('dotenv').config();
const express = require('express');
const mysql = require('mysql2/promise');

const app = express();
app.use(express.json());
app.use((req, res, next) => {
  console.log(req.method, req.url, JSON.stringify(req.body));
  next();
});

const db = mysql.createPool({
  host: process.env.DB_HOST || 'localhost',
  user: process.env.DB_USER || 'root',
  password: process.env.DB_PASS || '',
  database: process.env.DB_NAME || 'miapp',
});

// --- Usuarios ---
app.post('/register', async (req, res) => {
  const { username, password, nombre, rol, telefono } = req.body;
  try {
    const [r] = await db.execute(
      'INSERT INTO usuarios (username, password, nombre_completo, rol, telefono) VALUES (?,?,?,?,?)',
      [username, password, nombre, rol, telefono ?? '']
    );
    res.json({ id: r.insertId });
  } catch (e) {
    res.status(400).json({ error: 'Usuario ya existe' });
  }
});

app.post('/login', async (req, res) => {
  const { username, password } = req.body;
  const [rows] = await db.execute(
    'SELECT id FROM usuarios WHERE username=? AND password=?',
    [username, password]
  );
  if (!rows.length) return res.status(401).json({ error: 'Credenciales inválidas' });
  res.json({ id: rows[0].id });
});

app.get('/usuarios/:id', async (req, res) => {
  const [rows] = await db.execute('SELECT * FROM usuarios WHERE id=?', [req.params.id]);
  if (!rows.length) return res.status(404).json({ error: 'No existe' });
  const u = rows[0];
  res.json({
    username: u.username,
    nombre: u.nombre_completo,
    rol: u.rol,
    telefono: u.telefono ?? '',
  });
});

// --- Alertas ---
app.post('/alertas', async (req, res) => {
  const { cuartel, tipo, valor, fecha, obs } = req.body;
  const [r] = await db.execute(
    'INSERT INTO alertas (cuartel, tipo_evento, valor, fecha, observaciones) VALUES (?,?,?,?,?)',
    [cuartel, tipo, valor, fecha, obs]
  );
  res.json({ id: r.insertId });
});

app.get('/alertas', async (req, res) => {
  const [rows] = await db.execute('SELECT * FROM alertas ORDER BY id DESC');
  res.json(
    rows.map((a) => ({
      id: String(a.id),
      cuartel: a.cuartel ?? '',
      tipo_evento: a.tipo_evento ?? '',
      valor: a.valor ?? '',
      fecha: a.fecha ?? '',
      observaciones: a.observaciones ?? '',
    }))
  );
});

app.delete('/alertas/:id', async (req, res) => {
  const [r] = await db.execute('DELETE FROM alertas WHERE id=?', [req.params.id]);
  res.json({ affected: r.affectedRows });
});

// --- Sensores y actuadores ---
app.get('/sensores', async (req, res) => {
  const [rows] = await db.execute(
    'SELECT id, nombre, cuartel, valor, unidad, estado FROM sensores ORDER BY id'
  );
  res.json(rows);
});

app.put('/sensores/:id', async (req, res) => {
  await db.execute('UPDATE sensores SET estado=? WHERE id=?', [req.body.estado, req.params.id]);
  res.json({ ok: true });
});

app.get('/actuadores', async (req, res) => {
  const [rows] = await db.execute('SELECT id, nombre, activo FROM actuadores ORDER BY id');
  res.json(rows.map((a) => ({ id: a.id, nombre: a.nombre, activo: !!a.activo })));
});

app.put('/actuadores/:id', async (req, res) => {
  await db.execute('UPDATE actuadores SET activo=? WHERE id=?', [
    req.body.activo ? 1 : 0,
    req.params.id,
  ]);
  res.json({ ok: true });
});

const port = process.env.PORT || 3000;
app.listen(port, '0.0.0.0', () => console.log(`API en :${port}`));
