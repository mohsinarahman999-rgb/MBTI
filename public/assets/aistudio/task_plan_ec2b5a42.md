# 任务计划：MBTI 三难度等级（对标国际标准）

## 题量设计（已实施）
| 级别 | level | 题量 | 对标 |
|------|-------|------|------|
| 初级 | 1 | 40 | 行业速测版（每维度 10 题） |
| 中级 | 2 | 93 | MBTI Form M Step I 国际标准 |
| 高级 | 3 | 144 | MBTI Form Q Step II 深度版 |
| **合计** | | **277** | |

## 各维度题量
- 初级：EI/SN/TF/JP 各 10
- 中级：EI/SN/TF 各 23，JP 24（合计 93）
- 高级：各维度 36（合计 144）

## 数据库同步
```bash
cd backend
alembic upgrade head
python scripts/seed_questions.py
```

## 验证
```bash
python -c "import urllib.request,json; d=json.loads(urllib.request.urlopen('http://127.0.0.1:8000/api/questions?level=2&page_size=0').read()); print(d['data']['total'])"
# 应输出 93
```
