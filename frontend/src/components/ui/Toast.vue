<script setup lang="ts">
import { PhX } from '@phosphor-icons/vue';

import { useToast } from '@/composables/useToast';

const { toasts, dismiss } = useToast();
</script>

<template>
  <div class="toast toast-end toast-top z-50" role="status" aria-live="polite" aria-atomic="true">
    <div class="flex flex-col gap-2">
      <div
        v-for="t in toasts"
        :key="t.id"
        :class="['alert gap-3', t.type === 'success' ? 'alert-success' : 'alert-error']"
      >
        <span>{{ t.message }}</span>
        <button
          type="button"
          class="btn opacity-70 btn-ghost btn-sm hover:opacity-100"
          :aria-label="`Dismiss ${t.type} message`"
          @click="dismiss(t.id)"
        >
          <PhX size="{16}" />
        </button>
      </div>
    </div>
  </div>
</template>
