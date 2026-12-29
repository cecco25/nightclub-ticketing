<script setup lang="ts">
import { computed } from 'vue';
import type { TicketResponse } from '@/types/tickets';
import { formatDateTime } from '@/utils/formatters';

const props = defineProps<{
  ticket: TicketResponse;
  now: Date;
  loading: boolean;
}>();

const emit = defineEmits<{
  (e: 'buy', id: number): void;
}>();

const status = computed(() => {
  const start = props.ticket.startSaleDate ? new Date(props.ticket.startSaleDate) : null;
  const end = new Date(props.ticket.endSaleDate);

  if (start && !isNaN(start.getTime()) && props.now < start) return 'upcoming';
  if (!isNaN(end.getTime()) && props.now > end) return 'expired';
  if (props.ticket.availableQuantity <= 0) return 'outofstock';
  return 'active';
});

const countdown = computed(() => {
  if (status.value !== 'upcoming' || !props.ticket.startSaleDate) return '';
  
  const target = new Date(props.ticket.startSaleDate).getTime();
  const diff = target - props.now.getTime();
  if (diff <= 0) return '';

  const days = Math.floor(diff / 86400000);
  const hours = Math.floor((diff % 86400000) / 3600000);
  const minutes = Math.floor((diff % 3600000) / 60000);
  const seconds = Math.floor((diff % 60000) / 1000);

  let res = '';
  if (days > 0) res += `${days}g `;
  res += `${String(hours).padStart(2, '0')}h `;
  res += `${String(minutes).padStart(2, '0')}m `;
  res += `${String(seconds).padStart(2, '0')}s`;
  return res;
});
</script>

<template>
  <div
    class="card border border-base-300 bg-base-100"
    :class="{ 'opacity-60': status === 'expired' }"
  >
    <div class="card-body">
      <div class="flex items-start justify-between">
        <h3 class="card-title text-lg">{{ ticket.ticketTypeName }}</h3>
        <span v-if="status === 'expired'" class="badge badge-error badge-sm">Scaduto</span>
        <span v-else-if="status === 'outofstock'" class="badge badge-warning badge-sm">Esaurito</span>
      </div>
      
      <p class="text-2xl font-bold text-primary">€{{ ticket.price.toFixed(2) }}</p>
      
      <div class="mt-2 text-sm text-base-content/60">
        <template v-if="status === 'upcoming'">
          <p>Inizio vendita in:</p>
          <p class="text-lg font-mono font-bold text-secondary">
            {{ countdown }}
          </p>
          <p class="text-xs">il {{ formatDateTime(ticket.startSaleDate) }}</p>
        </template>
        <template v-else-if="status === 'expired'">
          <p>Vendite chiuse il {{ formatDateTime(ticket.endSaleDate) }}</p>
        </template>
        <template v-else>
          <p>{{ ticket.availableQuantity }} disponibili</p>
          <p class="text-xs">Fino al {{ formatDateTime(ticket.endSaleDate) }}</p>
        </template>
      </div>

      <div class="mt-4 card-actions justify-end">
        <button
          v-if="status === 'active'"
          class="btn btn-primary w-full"
          :disabled="loading"
          @click="emit('buy', ticket.id)"
        >
          <span v-if="loading" class="loading loading-sm loading-spinner"></span>
          Acquista
        </button>
        <button
          v-else-if="status === 'upcoming'"
          class="btn btn-outline btn-disabled w-full"
        >
          Prossimamente
        </button>
        <button
          v-else-if="status === 'outofstock'"
          class="btn btn-outline btn-disabled w-full"
        >
          Esaurito
        </button>
        <button
          v-else
          class="btn btn-outline btn-disabled w-full"
        >
          Vendite chiuse
        </button>
      </div>
    </div>
  </div>
</template>
