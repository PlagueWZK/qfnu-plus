import { ref } from 'vue'

/** 学生信息（跨视图共享，避免重复请求） */
export const studentInfo = ref(null)
