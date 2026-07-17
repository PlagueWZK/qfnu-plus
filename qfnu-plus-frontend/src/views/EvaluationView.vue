<script setup>
import { ref, computed, onMounted } from 'vue'
import { get, post } from '../api/index.js'

const step = ref('list')
const entries = ref([])
const results = ref([])
const loading = ref(true)
const evaluating = ref(false)
const submitting = ref(false)
const error = ref('')
const submitDone = ref(false)
const activeEntry = ref(null)
const showConfirm = ref(false)

onMounted(() => fetchEntries())

async function fetchEntries() {
  loading.value = true; error.value = ''
  try { entries.value = await get('/api/v1/evaluation') }
  catch (e) { error.value = e.message }
  finally { loading.value = false }
}

async function doAutoEvaluate(entry) {
  activeEntry.value = entry
  evaluating.value = true; error.value = ''
  try {
    results.value = await post(`/api/v1/evaluation/auto/${entry.index}`, {})
    step.value = 'result'
  } catch (e) { error.value = e.message }
  finally { evaluating.value = false }
}

async function doSubmit() {
  showConfirm.value = false
  submitting.value = true; error.value = ''
  try {
    await post(`/api/v1/evaluation/submit/${activeEntry.value.index}`, {})
    submitDone.value = true
  } catch (e) { error.value = e.message }
  finally { submitting.value = false }
}

function goBack() {
  step.value = 'list'; results.value = [];
  submitDone.value = false; showConfirm.value = false
}

const okCount = computed(() => results.value.filter(r => r.success).length)
const failCount = computed(() => results.value.filter(r => !r.success).length)
const totalCount = computed(() => results.value.length)
const avgScore = computed(() => {
  const ok = results.value.filter(r => r.success)
  if (!ok.length) return '—'
  return (ok.reduce((s, r) => s + r.score, 0) / ok.length).toFixed(1)
})
const fullCount = computed(() => results.value.filter(r => r.scheme === 'CLOSEST_TO_FULL').length)
const near90Count = computed(() => results.value.filter(r => r.scheme === 'CLOSEST_TO_90').length)
</script>

<template>
  <div>
    <div class="page-header"><h1>自动评教</h1></div>

    <!-- states -->
    <div v-if="loading" class="state-box"><div class="loader"></div><p>加载中…</p></div>
    <div v-else-if="error && step==='list'" class="state-box">
      <p class="state-error">{{ error }}</p>
      <button class="btn-retry" @click="fetchEntries">重试</button>
    </div>

    <!-- ════ Step: entry list ════ -->
    <template v-else-if="step==='list'">
      <div v-if="entries.length===0" class="empty">暂无可评教的入口</div>
      <div v-else v-for="e in entries" :key="e.index" class="entry-card">
        <div class="ec-left">
          <div class="ec-badge">{{ e.category?.charAt?.(0) ?? '评' }}</div>
        </div>
        <div class="ec-body">
          <div class="ec-title">{{ e.category }}</div>
          <div class="ec-sub">{{ e.term }} · {{ e.batch }}</div>
          <div class="ec-date">⏰ {{ e.startDate }} ~ {{ e.endDate }}</div>
        </div>
        <button class="btn-eval" @click="doAutoEvaluate(e)" :disabled="evaluating">
          {{ evaluating ? '评教中…' : '一键评教' }}
        </button>
      </div>
    </template>

    <!-- ════ Step: evaluating progress ════ -->
    <div v-else-if="evaluating" class="state-box">
      <div class="loader"></div>
      <p>正在自动评教，请稍候…</p>
    </div>

    <!-- ════ Step: result ════ -->
    <template v-else-if="step==='result'">
      <button class="btn-back" @click="goBack">← 返回入口列表</button>

      <!-- error -->
      <div v-if="error" class="state-box">
        <p class="state-error">{{ error }}</p>
        <button class="btn-retry" @click="goBack">返回</button>
      </div>

      <template v-else>
        <!-- done banner -->
        <div v-if="submitDone" class="done-banner">
          <span class="done-icon">✅</span>
          <span>评教已最终提交成功</span>
        </div>

        <!-- summary stats -->
        <div v-if="!submitDone" class="summary-bar">
          <span>评分完成：</span>
          <span class="ok">{{ okCount }} 成功</span>
          <span v-if="failCount" class="sep">·</span>
          <span v-if="failCount" class="fail">{{ failCount }} 失败</span>
        </div>

        <!-- stats cards -->
        <div class="stats-row">
          <div class="stat-card"><div class="sv">{{ totalCount }}</div><div class="sl">总课程</div></div>
          <div class="stat-card"><div class="sv">{{ avgScore }}</div><div class="sl">平均分</div></div>
          <div class="stat-card"><div class="sv">{{ fullCount }}</div><div class="sl">接近满分</div></div>
          <div class="stat-card"><div class="sv">{{ near90Count }}</div><div class="sl">接近90分</div></div>
        </div>

        <!-- course list -->
        <div class="card">
          <div v-for="r in results" :key="r.course.courseId" class="result-item">
            <div class="ri-top">
              <span class="ri-name">{{ r.course.courseName }}</span>
              <span class="ri-score" :class="r.success?'ok':'fail'">
                {{ r.success ? r.score?.toFixed?.(1)+'分' : '失败' }}
              </span>
            </div>
            <div class="ri-meta">
              <span>{{ r.course.teacher }}</span>
              <span class="ri-scheme">{{ r.scheme==='CLOSEST_TO_FULL' ? '🎯 接近满分' : '📊 接近90分' }}</span>
            </div>
            <div v-if="r.errorMessage" class="ri-err">⚠ {{ r.errorMessage }}</div>
          </div>
        </div>

        <!-- submit -->
        <div v-if="!submitDone && okCount > 0" class="submit-area">
          <p class="submit-warn">⚠️ 提交后不可修改，请确认评分结果无误</p>
          <button class="btn-submit" :disabled="submitting" @click="showConfirm = true">
            {{ submitting ? '提交中…' : '最终提交评教' }}
          </button>
        </div>
      </template>
    </template>

    <!-- ════ Confirm modal ════ -->
    <Teleport to="body">
      <div v-if="showConfirm" class="modal-backdrop" @click.self="showConfirm = false">
        <div class="modal">
          <div class="modal-icon">⚠️</div>
          <h3 class="modal-title">确认提交评教</h3>
          <p class="modal-body">提交后将<b>无法修改</b>评教结果，确定要最终提交吗？</p>
          <div class="modal-actions">
            <button class="btn-cancel" @click="showConfirm = false">取消</button>
            <button class="btn-danger" @click="doSubmit">确认提交</button>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<style scoped>
.page-header { margin-bottom: 16px; }
.page-header h1 { font-size: 20px; font-weight: 700; color: var(--ink); }

/* ── states ── */
.state-box { display: flex; flex-direction: column; align-items: center; gap: 16px;
  padding: 64px 0; color: var(--ink-muted); font-size: 15px; }
.state-error { color: var(--seal); font-size: 14px; text-align: center; max-width: 280px; line-height: 1.6; }
.btn-retry { padding: 8px 24px; background: var(--surface); color: var(--ink);
  border: 1px solid var(--border); border-radius: var(--radius-sm); font-size: 14px; cursor: pointer; }
.loader { width: 24px; height: 24px; border: 2px solid var(--border);
  border-top-color: var(--ink-muted); border-radius: 50%; animation: spin 0.7s linear infinite; }
@keyframes spin { to { transform: rotate(360deg); } }
.empty { text-align: center; padding: 64px 0; color: var(--ink-muted); font-size: 14px; }

/* ── entry list ── */
.entry-card {
  display: flex; align-items: center; gap: 14px; padding: 16px;
  background: var(--surface); border-radius: var(--radius-md);
  box-shadow: var(--card-shadow); border: 1px solid var(--border); margin-bottom: 12px;
}
.ec-left { flex-shrink: 0; }
.ec-badge {
  width: 40px; height: 40px; border-radius: 10px;
  background: var(--paper); color: var(--ink-light);
  font-size: 18px; font-weight: 700;
  display: flex; align-items: center; justify-content: center;
}
.ec-body { flex: 1; min-width: 0; }
.ec-title { font-size: 15px; font-weight: 600; color: var(--ink); }
.ec-sub { font-size: 13px; color: var(--ink-muted); margin-top: 2px; }
.ec-date { font-size: 12px; color: var(--ink-muted); margin-top: 4px; }
.btn-eval {
  flex-shrink: 0; padding: 10px 18px; background: var(--seal); color: #fff;
  border: none; border-radius: var(--radius-sm); font-size: 14px; font-weight: 600;
  font-family: inherit; cursor: pointer; transition: background 0.2s;
  white-space: nowrap;
}
.btn-eval:hover:not(:disabled) { background: var(--seal-hover); }
.btn-eval:disabled { opacity: 0.6; cursor: not-allowed; }

/* ── done banner ── */
.done-banner {
  display: flex; align-items: center; justify-content: center; gap: 8px;
  padding: 16px; background: #ECFDF5; color: #065F46;
  border-radius: var(--radius-md); font-size: 16px; font-weight: 600;
  margin-bottom: 20px;
}
.done-icon { font-size: 20px; }

/* ── summary ── */
.summary-bar { font-size: 15px; padding: 12px 16px; background: var(--surface);
  border-radius: var(--radius-md); border: 1px solid var(--border); margin-bottom: 14px; }
.ok { color: #059669; font-weight: 600; }
.fail { color: #DC2626; font-weight: 600; }
.sep { margin: 0 4px; color: var(--ink-muted); }

.btn-back { background: none; border: none; color: var(--ink-muted); font-size: 14px;
  padding: 0; margin-bottom: 12px; cursor: pointer; font-family: inherit; }
.btn-back:hover { color: var(--ink); }

/* ── stats ── */
.stats-row { display: grid; grid-template-columns: repeat(4,1fr); gap: 10px; margin-bottom: 16px; }
.stat-card { background: var(--surface); border-radius: var(--radius-md); padding: 14px 8px;
  text-align: center; box-shadow: var(--card-shadow); border: 1px solid var(--border); }
.sv { font-size: 20px; font-weight: 700; color: var(--ink); line-height: 1.2; }
.sl { font-size: 12px; color: var(--ink-muted); margin-top: 2px; }

/* ── course result list ── */
.card { background: var(--surface); border-radius: var(--radius-md);
  box-shadow: var(--card-shadow); border: 1px solid var(--border); padding: 4px 16px; }
.result-item { padding: 14px 0; border-bottom: 1px solid var(--border); }
.result-item:last-child { border-bottom: none; }
.ri-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 4px; }
.ri-name { font-size: 15px; font-weight: 600; color: var(--ink); flex: 1; }
.ri-score { font-size: 15px; font-weight: 700; white-space: nowrap; }
.ri-score.ok { color: #059669; }
.ri-score.fail { color: #DC2626; }
.ri-meta { display: flex; flex-wrap: wrap; gap: 12px; font-size: 13px; color: var(--ink-muted); }
.ri-scheme { opacity: 0.8; }
.ri-err { font-size: 12px; color: #DC2626; margin-top: 4px; }

/* ── submit area ── */
.submit-area { margin-top: 20px; }
.submit-warn { font-size: 13px; color: var(--ink-muted); text-align: center; margin-bottom: 12px; }
.btn-submit {
  width: 100%; padding: 14px;
  background: var(--seal); color: #fff; border: none;
  border-radius: var(--radius-sm); font-size: 15px; font-weight: 600;
  font-family: inherit; cursor: pointer; transition: background 0.2s;
}
.btn-submit:hover:not(:disabled) { background: var(--seal-hover); }
.btn-submit:disabled { opacity: 0.6; cursor: not-allowed; }

/* ═══════ Confirm modal ═══════ */
.modal-backdrop {
  position: fixed; inset: 0; z-index: 1000;
  background: rgba(0,0,0,0.35);
  display: flex; align-items: center; justify-content: center;
  padding: 24px;
  backdrop-filter: blur(2px);
}
.modal {
  background: var(--surface); border-radius: var(--radius-lg);
  padding: 32px 24px 24px; max-width: 340px; width: 100%;
  text-align: center;
  box-shadow: 0 20px 60px rgba(0,0,0,0.15);
}
.modal-icon { font-size: 40px; margin-bottom: 12px; }
.modal-title { font-size: 18px; font-weight: 700; color: var(--ink); margin-bottom: 8px; }
.modal-body { font-size: 14px; color: var(--ink-light); line-height: 1.6; margin-bottom: 24px; }
.modal-actions { display: flex; gap: 12px; }
.btn-cancel {
  flex: 1; padding: 12px; background: var(--paper); color: var(--ink-light);
  border: 1px solid var(--border); border-radius: var(--radius-sm);
  font-size: 15px; font-weight: 500; font-family: inherit; cursor: pointer;
}
.btn-danger {
  flex: 1; padding: 12px; background: var(--seal); color: #fff;
  border: none; border-radius: var(--radius-sm);
  font-size: 15px; font-weight: 600; font-family: inherit; cursor: pointer;
}

@media (min-width: 640px) {
  .entry-card { padding: 20px; }
  .stats-row { gap: 14px; }
  .stat-card { padding: 18px 12px; }
  .sv { font-size: 24px; }
  .card { padding: 4px 20px; }
}
</style>
