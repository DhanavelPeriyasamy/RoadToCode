import { test } from 'node:test';
import assert from 'node:assert/strict';
import { neonEnvironment } from './neon-env.mjs';
const secret = 'ci-only-test-secret-with-at-least-32-bytes';
test('uses the unpooled URI and decodes credentials without embedding them in JDBC',()=>{
  const e = neonEnvironment({JWT_SECRET:secret,DATABASE_URL:'postgresql://r:p@ep-test-pooler.neon.tech/db',DATABASE_URL_UNPOOLED:'postgresql://role%40dev:p%40ss%3Aword@ep-test.neon.tech/db?sslmode=require&channel_binding=require'});
  assert.equal(e.DATABASE_USER,'role@dev'); assert.equal(e.DATABASE_PASSWORD,'p@ss:word');
  assert.match(e.DATABASE_URL,/^jdbc:postgresql:\/\/ep-test.neon.tech\/db\?/);
  assert.match(e.DATABASE_URL,/sslmode=verify-full/); assert.match(e.DATABASE_URL,/channelBinding=require/);
  assert.ok(!e.DATABASE_URL.includes('p@ss')); assert.ok(!e.DATABASE_URL.includes('role@dev'));
});
test('accepts a direct DATABASE_URL',()=>assert.equal(neonEnvironment({JWT_SECRET:secret,DATABASE_URL:'postgres://r:p@ep-test.neon.tech/db'}).DATABASE_USER,'r'));
test('rejects pooled-only connection, invalid URI, and weak JWT secret',()=>{
  assert.throws(()=>neonEnvironment({JWT_SECRET:secret,DATABASE_URL:'postgres://r:p@ep-test-pooler.neon.tech/db'}),/direct/);
  assert.throws(()=>neonEnvironment({JWT_SECRET:secret,DATABASE_URL:'https://example.org'}),/PostgreSQL/);
  assert.throws(()=>neonEnvironment({JWT_SECRET:'short',DATABASE_URL:'postgres://r:p@ep-test.neon.tech/db'}),/JWT_SECRET/);
});
