// Map Neon connection credentials into the Spring Boot datasource contract.
export function neonEnvironment(env) {
  const source = env.DATABASE_URL_UNPOOLED || env.DIRECT_URL || env.DATABASE_URL;
  if (!source) throw new Error('DATABASE_URL is missing. Run neon init and neon deploy.');
  let url;
  try { url = new URL(source); } catch { throw new Error('The PostgreSQL connection URI is invalid.'); }
  if (!['postgres:', 'postgresql:'].includes(url.protocol) || !url.hostname || !url.username || !url.password || url.pathname.length < 2 || url.hash) {
    throw new Error('A PostgreSQL URI containing host, database, role and password is required.');
  }
  if (url.hostname.includes('-pooler.')) throw new Error('Use the direct Neon connection URI (DATABASE_URL_UNPOOLED) for Flyway and JDBC.');
  let username, password;
  try { username = decodeURIComponent(url.username); password = decodeURIComponent(url.password); }
  catch { throw new Error('Invalid percent encoding in PostgreSQL credentials.'); }
  const query = new URLSearchParams({
    sslmode: 'verify-full',
    sslfactory: 'org.postgresql.ssl.DefaultJavaSSLFactory',
    channelBinding: 'require',
    connectTimeout: '30'
  });
  const jdbc = 'jdbc:postgresql://' + url.host + url.pathname + '?' + query.toString();
  if (Buffer.byteLength(env.JWT_SECRET || '', 'utf8') < 32) throw new Error('Set JWT_SECRET to at least 32 random bytes before starting the backend.');
  return {...env, DATABASE_URL: jdbc, DATABASE_USER: username, DATABASE_PASSWORD: password};
}
