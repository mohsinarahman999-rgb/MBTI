package com.example.data

import com.example.data.model.AuditFinding
import com.example.data.model.AuditSeverity
import com.example.data.model.StackModule
import com.example.data.model.TierBankMetric

/**
 * Direct diagnostic findings parsed from the user's attached mbti-h5 project & deployment files:
 * - deploy_log_tail_09026c10.txt
 * - .env_61492e84.example
 * - config_1287341b.yml
 * - docker-compose_db0a8182.yml
 * - README_396e9576.md
 * - start_916167b4.bat / start_all_916167b4.bat
 * - task_plan_ec2b5a42.md
 * - .gitignore_26806c02
 */
object ProjectAuditData {
    val findings: List<AuditFinding> = listOf(
        AuditFinding(
            id = "db_missing_email_col",
            severity = AuditSeverity.CRITICAL,
            categoryEn = "Database Schema",
            categoryZh = "数据库结构",
            titleEn = "Missing column `users.email` in MySQL",
            titleZh = "MySQL 缺少 `users.email` 字段",
            sourceFile = "deploy_log_tail_09026c10.txt",
            summaryEn = "Alembic reports revision `008 (head)` yet FastAPI crashed on `OperationalError (1054)` querying `users.email`, `email_verified`, and password reset columns.",
            summaryZh = "虽然 Alembic 显示已升至 `008 (head)`，但 FastAPI 运行报错 `OperationalError (1054)`：查询 `users.email` 等字段不存在。",
            evidence = "(pymysql.err.OperationalError) (1054, \"Unknown column 'users.email' in 'field list'\")\n\nMissing columns referenced by SQLAlchemy User model:\n• users.email\n• users.email_verified\n• users.email_verify_token\n• users.email_verify_expires\n• users.password_reset_token\n• users.password_reset_expires",
            remediationEn = "Check the live `users` table schema against migration 008. Likely `alembic stamp` skipped DDL or `AUTO_CREATE_TABLES` ran on an older schema. Add the missing columns via a new migration (009) instead of manual drift.",
            remediationZh = "核对线上 `users` 表结构与 008 迁移脚本。可能是曾执行过 `alembic stamp` 跳过了 DDL。建议新增 009 迁移脚本补齐缺失字段并重启后端。",
            fixCommand = "SHOW COLUMNS FROM users;\nalembic history --verbose\n# Add 009 migration for email & reset cols, then:\nalembic upgrade head && supervisorctl restart mbti-backend"
        ),
        AuditFinding(
            id = "sec_hardcoded_secrets",
            severity = AuditSeverity.CRITICAL,
            categoryEn = "Security",
            categoryZh = "安全隐患",
            titleEn = "Default credentials & JWT secret exposed",
            titleZh = "默认管理员密码与 JWT 密钥暴露",
            sourceFile = ".env_61492e84.example · config_1287341b.yml",
            summaryEn = "Weak development defaults (`admin123`, `mbti_root_2024`, `dev-change-this-secret-key-in-production`) are committed in config and Docker files.",
            summaryZh = "配置文件与 Docker 编排中存在明文默认口令（`admin123`、`mbti_root_2024` 及开发态 JWT 密钥），生产环境存在严重风险。",
            evidence = "JWT_SECRET_KEY=\"dev-change-this-secret-key-in-production\"\nADMIN_USERNAME=\"admin\"\nADMIN_PASSWORD=\"admin123\"\nMYSQL_ROOT_PASSWORD: mbti_root_2024",
            remediationEn = "Rotate MySQL root password, generate a 64-hex JWT secret, set a strong admin password (or empty string to auto-generate on seed), and load exclusively via server `.env`.",
            remediationZh = "立即轮换 MySQL root 密码，生成随机 64 位 JWT 密钥，修改管理员强密码，并仅通过服务器 `.env` 注入。",
            fixCommand = "python -c \"import secrets; print(secrets.token_hex(32))\""
        ),
        AuditFinding(
            id = "sec_redis_no_auth",
            severity = AuditSeverity.WARNING,
            categoryEn = "Infrastructure",
            categoryZh = "基础设施",
            titleEn = "Redis exposed on port 6479 with empty password",
            titleZh = "Redis 暴露 6479 端口且未设密码",
            sourceFile = "config_1287341b.yml · docker-compose_db0a8182.yml",
            summaryEn = "Docker Compose maps host `6479:6379` while `config.yml` leaves Redis password blank. If firewall rules allow external access, cache/session data is exposed.",
            summaryZh = "Docker 将 Redis 映射到宿主机 `6479` 且密码为空，若防火墙未收紧仅本机访问，可能导致缓存与会话被未授权读取。",
            evidence = "ports: [\"6479:6379\"]\nredis:\n  password: \"\"\n  url: \"redis://localhost:6479/0\"",
            remediationEn = "Bind Docker ports to `127.0.0.1:6479:6379` and `127.0.0.1:3316:3306`, and enable `requirepass` in `redis.conf` for production.",
            remediationZh = "将端口绑定收紧为 `127.0.0.1:6479:6379` 与 `127.0.0.1:3316:3306`，并在 `redis.conf` 中开启 `requirepass`。",
            fixCommand = "ports:\n  - \"127.0.0.1:3316:3306\"\n  - \"127.0.0.1:6479:6379\""
        ),
        AuditFinding(
            id = "cfg_auto_create_tables",
            severity = AuditSeverity.WARNING,
            categoryEn = "Migrations",
            categoryZh = "迁移策略",
            titleEn = "`AUTO_CREATE_TABLES=true` alongside Alembic",
            titleZh = "`AUTO_CREATE_TABLES=true` 与 Alembic 并存",
            sourceFile = ".env_61492e84.example · deploy_log_tail_09026c10.txt",
            summaryEn = "Combining SQLAlchemy `create_all` with Alembic can mask missing ALTER migrations and directly contributes to schema drift like the `users.email` crash.",
            summaryZh = "同时开启 `create_all` 与 Alembic 容易掩盖缺失的字段变更迁移，正是造成本次线上表结构漂移的常见诱因。",
            evidence = "AUTO_CREATE_TABLES=true\n# Deploy log also runs:\nalembic upgrade head  -> 008 (head)",
            remediationEn = "Set `AUTO_CREATE_TABLES=false` in staging/production so Alembic is the single source of truth for schema changes.",
            remediationZh = "在测试及生产环境将 `AUTO_CREATE_TABLES=false`，确保 Alembic 作为表结构唯一事实来源。",
            fixCommand = "AUTO_CREATE_TABLES=false"
        ),
        AuditFinding(
            id = "ops_duplicate_bat",
            severity = AuditSeverity.INFO,
            categoryEn = "DevEx",
            categoryZh = "开发体验",
            titleEn = "Duplicate startup scripts (`start.bat` & `start_all.bat`)",
            titleZh = "启动脚本重复（`start.bat` 与 `start_all.bat`）",
            sourceFile = "start_916167b4.bat · start_all_916167b4.bat",
            summaryEn = "Both Windows batch scripts are byte-for-byte identical, killing ports 8000 and 3100 then starting FastAPI and Vite (`pnpm dev`). Note `.env.example` CORS lists port `5173` instead of `3100`.",
            summaryZh = "两个 Windows 启动脚本内容完全一致，且前端启动端口为 `3100`，而 `.env.example` 中 CORS 允许的是 `5173`，本地联调易遇跨域问题。",
            evidence = "start.bat: FRONTEND_PORT=3100\n.env.example: CORS_ORIGINS=\"http://localhost:5173,http://127.0.0.1:5173\"",
            remediationEn = "Keep a single launcher script and add `http://localhost:3100` to local `CORS_ORIGINS` (using exact domain in prod).",
            remediationZh = "保留单一启动脚本，并在本地 `CORS_ORIGINS` 中补充 `http://localhost:3100`。",
            fixCommand = "CORS_ORIGINS=\"http://localhost:3100,http://127.0.0.1:3100\""
        ),
        AuditFinding(
            id = "bank_verified_277",
            severity = AuditSeverity.HEALTHY,
            categoryEn = "Question Bank",
            categoryZh = "题库校验",
            titleEn = "277 bilingual questions & 16 types seeded",
            titleZh = "277 道双语题目与 16 型人格已验证",
            sourceFile = "deploy_log_tail_09026c10.txt · task_plan_ec2b5a42.md",
            summaryEn = "Deploy log confirms all 3 international benchmark tiers (`40 + 93 + 144 = 277`), balanced across EI/SN/TF/JP, plus Nginx syntax OK and clean reload.",
            summaryZh = "部署日志确认 3 个难度等级（`40 + 93 + 144 = 277`）均已按维度均衡导入，Nginx 校验与重载正常。",
            evidence = "Level 1: 40  (EI:10 | SN:10 | TF:10 | JP:10)\nLevel 2: 93  (EI:23 | SN:23 | TF:23 | JP:24)\nLevel 3: 144 (EI:36 | SN:36 | TF:36 | JP:36)\nnginx: configuration file test is successful",
            remediationEn = "Verify live API count with `/api/questions?level=2&page_size=0` once `users.email` migration is repaired.",
            remediationZh = "修复 `users.email` 迁移后，访问 `/api/questions?level=2&page_size=0` 复核返回总数是否为 93。",
            fixCommand = "curl -s \"http://127.0.0.1:8000/api/questions?level=2&page_size=0\""
        )
    )

    val questionBankMetrics: List<TierBankMetric> = listOf(
        TierBankMetric(1, "Level 1 · Quick", "初级速测", 40, 10, 10, 10, 10),
        TierBankMetric(2, "Level 2 · Form M", "中级标准", 93, 23, 23, 23, 24),
        TierBankMetric(3, "Level 3 · Form Q", "高级深度", 144, 36, 36, 36, 36)
    )

    val stackModules: List<StackModule> = listOf(
        StackModule("Frontend H5 & Admin", "前端 H5 与后台", "Vue 3 + pnpm (dev :3100)", "README_396e9576.md"),
        StackModule("Backend API", "后端 API 服务", "FastAPI + SQLAlchemy + Alembic (008)", "deploy_log_tail_09026c10.txt"),
        StackModule("Core v1 Routes", "核心业务接口", "auth · compare · questions · share · stats · tests · users", "deploy_log_tail_09026c10.txt"),
        StackModule("Admin Console API", "管理后台接口", "dashboard · candidates · questions · sessions · types · users", "deploy_log_tail_09026c10.txt"),
        StackModule("Domain Services", "领域服务层", "mbti · compare · share · quote · email · zodiac / 28 mansions", "deploy_log_tail_09026c10.txt"),
        StackModule("Data & Cache", "数据库与缓存", "MySQL 8.0 (:3316) · Redis 7 (:6479)", "docker-compose_db0a8182.yml")
    )
}
