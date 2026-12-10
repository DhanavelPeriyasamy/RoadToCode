# Browser execution

RoadToCode's Run code action uses client-side runtimes and does not create a server submission. No paid execution API, API key or dedicated execution VM is required for this practice mode. Python and C++ use Runno WebAssembly/WASI; JavaScript uses the Runno QuickJS runtime and a narrow stdin compatibility shim (not a complete Node.js installation). Java uses the CheerpJ 5 CDN and a fixed compiler bridge served as a JAR by the existing Render backend. Source and input travel to the Java iframe through postMessage, not to an HTTP compilation endpoint. Built with CheerpJ (https://cheerpj.com/); its Community License covers individual personal projects with attribution. Review licensing if ownership or commercial use changes. Runno is MIT licensed.

Java requires a public class Main with a static main method. The browser JDK uses its compiler and executes bytecode on the device. The Java frame is hosted on the existing separate backend origin to avoid access to frontend sessions, checks the parent origin, and receives no JWT or database secrets. Its static asset endpoints never accept user source or run code on the backend. Java first-run startup requires downloading the JDK and may be slower. C++ uses Runno's Clang toolchain and standard library, not the independent judge's GCC 14. Some native APIs, libraries and language features may be unavailable. JavaScript supports console.log, readline, prompt and a narrow require('fs').readFileSync(0,'utf8') stdin shim. Input and output are capped; WASI workers are terminated on timeout or cancellation. Java uses a disposable iframe and a bounded output bridge; browser-level memory limits and responsiveness depend on the device and runtime.

Open the website directly in a current Chromium-based browser (Chrome/Edge). Cross-origin isolation headers enable SharedArrayBuffer for WASI. The Java frame uses a separate origin and restricted framing policy. Runtime assets come from public CDNs and may be cached; first run needs an internet connection. Hosting and bandwidth remain subject to existing provider free-tier terms. Source code is not sent to an external compilation service. Do not use untrusted code or paste secrets; browser execution is not equivalent to a trusted server sandbox.

Local results are not official verdicts, are not stored as accepted submissions, and do not modify rankings. Hidden cases and expected answers remain on Neon. Submit requires an authenticated account and a recently connected trusted worker; the independent gVisor judge is the only server-side evaluation engine. No third-party compilation API is configured. Existing queued records are preserved.

Deploy the latest backend and frontend. Render must serve /browser-java/index.html and /browser-java/bridge.jar. Vercel must use the configured COOP and COEP headers and the correct VITE_API_URL. Browser CI runs actual programs in Chromium; unit tests on the server check only the fixed Java bridge with trusted fixtures. Check the workflow results and test the deployed site after runtime changes.

## Deploying this repository

Deploy `road_to_code` on Vercel with root directory `frontend`, and deploy its backend on Render (root directory `backend`, Docker). Set VITE_API_URL to the actual backend HTTPS origin, and include the exact deployed Vercel origin in Render CORS_ORIGINS (comma-separated if retaining another frontend). The Java frame-ancestors policy accepts these configured origins; the Java iframe handshakes using its parent origin and a per-run nonce. The separate Java asset host can be configured with VITE_JAVA_RUNNER_URL when VITE_API_URL is not an absolute backend URL. The frame permits CheerpJ CDN styles and nested runtime frames; the main application does not loosen its framing policy. The C++ browser toolchain selects C++17. Local results are not trusted server verdicts.

## Run and Submit

Run evaluates every public example on the device and displays passed-case totals, actual output and expected output. Submit becomes available only after the same language and source pass every public case; editing the solution or changing languages invalidates that run. Signing in is required for persistent submissions. Submit sends the source to the authenticated API; the independent judge recompiles and evaluates the public and private cases. Only a verified ACCEPTED verdict records the problem as solved. The solved library status is loaded from all accepted server submissions, not only the recent submission history. If the independent judge is offline, Submit reports that the submission service is unavailable instead of producing a false verdict.

## Native input and output

The original imported case data stays unchanged in PostgreSQL. The public API exposes a practiceInput and practiceOutput representation alongside the original public values. New submissions explicitly request the TYPED input format. The API persists the chosen format, and the independent judge uses the same conversion rules before executing cases. Existing submissions and older API clients retain their original input contract.

- Scalars: read an integer, decimal, boolean or text line directly. Strings do not have surrounding quotation marks. Empty strings occupy an empty line.
- Fixed tuples: read each argument in the order described, with no tuple-length header.
- Arrays: read the length first, then one scalar per line. Nested arrays each have their own length prefix. A missing tree node is written as null.
- Output: print only the answer. String results can be printed directly. Booleans accept true/false or Python True/False. Numeric flat arrays can be printed as whitespace-separated values or bracketed lists. Nested lists use bracketed structured output. Numeric comparisons retain arbitrary precision. Legacy structured output remains accepted for typed cases.

For example, the parity challenge can use Java Scanner.nextLong(), Python int(input()), C++ cin, or JavaScript Number(readline()). JavaScript readline() is provided in both the browser and the independent Node.js execution image. Source code does not need to parse JSON or read sys.stdin or filesystem handles. No new paid service is used.

## Upgrade order

Deploy the updated backend first (Flyway V6 adds a submission input-format column; existing rows retain the old format), then deploy the frontend. For verified submissions, rebuild all execution images, rerun infrastructure/scripts/prepare-judge-role.sql to grant the restricted judge role read access to the new column, and rebuild/restart the independent worker before accepting typed submissions. Do not use an older worker with new typed submissions. See the dedicated judge deployment procedure for the host and isolation requirements.
