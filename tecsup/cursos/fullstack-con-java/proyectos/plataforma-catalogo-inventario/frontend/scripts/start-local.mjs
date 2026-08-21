import { spawn } from "node:child_process";
import { dirname, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const projectDirectory = resolve(dirname(fileURLToPath(import.meta.url)), "..");
const productosDirectory = resolve(
  projectDirectory,
  "..",
  "backend",
  "ms-productos"
);
const pedidosDirectory = resolve(
  projectDirectory,
  "..",
  "backend",
  "ms-pedidos"
);

const processes = [
  spawn("cmd.exe", ["/d", "/s", "/c", "mvnw.cmd spring-boot:run"], {
    cwd: productosDirectory,
    stdio: "inherit"
  }),
  spawn("cmd.exe", ["/d", "/s", "/c", "mvnw.cmd spring-boot:run"], {
    cwd: pedidosDirectory,
    stdio: "inherit"
  }),
  spawn("cmd.exe", ["/d", "/s", "/c", "npm run dev"], {
    cwd: projectDirectory,
    stdio: "inherit"
  })
];

function stopProcesses() {
  for (const child of processes) {
    if (!child.killed) child.kill();
  }
}

for (const child of processes) {
  child.on("exit", (code) => {
    if (code && code !== 0) {
      stopProcesses();
      process.exitCode = code;
    }
  });
}

process.on("SIGINT", stopProcesses);
process.on("SIGTERM", stopProcesses);
