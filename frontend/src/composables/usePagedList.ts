import { onBeforeUnmount, ref, shallowRef } from 'vue'
import type { PageResult } from '../api/contract'
import { errorMessage } from '../api/contract'
import { lastPage } from '../utils/management'
export function usePagedList<T>(fetchPage: (page: number, size: number) => Promise<PageResult<T>>) {
  const rows = shallowRef<T[]>([])
  const total = ref(0), page = ref(1), size = ref(10)
  const loading = ref(false), error = ref('')
  let sequence = 0
  onBeforeUnmount(() => { sequence++ })
  async function load(reset = false): Promise<void> {
    if (reset) page.value = 1
    const request = ++sequence
    loading.value = true
    error.value = ''
    rows.value = []
    try {
      let result = await fetchPage(page.value, size.value)
      if (request !== sequence) return
      const max = lastPage(result.total, size.value)
      if (page.value > max) {
        page.value = max
        result = await fetchPage(page.value, size.value)
        if (request !== sequence) return
      }
      rows.value = result.records
      total.value = result.total
    } catch (cause) {
      if (request === sequence) { error.value = errorMessage(cause); total.value = 0 }
    } finally { if (request === sequence) loading.value = false }
  }
  function changePage(value: number) { if (value === page.value) return; page.value = value; void load() }
  function changeSize(value: number) { if (value === size.value) return; size.value = value; void load(true) }
  return { rows, total, page, size, loading, error, load, changePage, changeSize }
}
