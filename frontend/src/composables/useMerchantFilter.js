import { ref, computed } from 'vue'

const merchants = ref([])
const selectedIds = ref([])
const effectiveIds = computed(() =>
  selectedIds.value.length === 0 ? merchants.value.map(m => m.id) : selectedIds.value
)

export function useMerchantFilter() {
  return { merchants, selectedIds, effectiveIds }
}
