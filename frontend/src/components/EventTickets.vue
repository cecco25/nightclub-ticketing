<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch } from 'vue';
import type { TicketResponse } from '@/types/tickets';
import { purchasesApi } from '@/services';
import TicketCard from './TicketCard.vue';

const props = defineProps<{
  tickets: TicketResponse[];
  eventId: string;
  isAuthed: boolean;
}>();

const loading = ref<number | null>(null);
const error = ref<string | null>(null);
const now = ref(new Date());
let timer: number | null = null;

function startTimer() {
  if (timer) return;
  timer = window.setInterval(() => {
    now.value = new Date();
  }, 1000);
}

function stopTimer() {
  if (timer) {
    clearInterval(timer);
    timer = null;
  }
}

// Optimization: Only run timer if there are tickets that need a countdown
function checkNeedTimer() {
  const needsTimer = props.tickets.some(t => {
    const start = t.startSaleDate ? new Date(t.startSaleDate) : null;
    return start && !isNaN(start.getTime()) && start > new Date();
  });

  if (needsTimer) {
    startTimer();
  } else {
    stopTimer();
  }
}

onMounted(() => {
  checkNeedTimer();
});

onUnmounted(() => {
  stopTimer();
});

watch(() => props.tickets, checkNeedTimer, { deep: true });

async function buy(ticketId: number) {
  if (!props.isAuthed) {
    window.location.href = `/login?redirect=/events/${props.eventId}`;
    return;
  }
  loading.value = ticketId;
  error.value = null;
  try {
    const { checkoutUrl } = await purchasesApi.checkout(ticketId);
    window.location.href = checkoutUrl;
  } catch (err) {
    error.value = err instanceof Error ? err.message : 'Errore durante il checkout';
  } finally {
    loading.value = null;
  }
}
</script>

<template>
  <div>
    <div v-if="error" class="mb-4 alert alert-error">
      <span>{{ error }}</span>
    </div>

    <div v-if="tickets.length === 0" class="py-10 text-center text-base-content/50">
      Nessun biglietto disponibile per questo evento.
    </div>

    <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
      <TicketCard
        v-for="ticket in tickets"
        :key="ticket.id"
        :ticket="ticket"
        :now="now"
        :loading="loading === ticket.id"
        @buy="buy"
      />
    </div>
  </div>
</template>
