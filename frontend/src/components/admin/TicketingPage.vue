<script setup lang="ts">
import { PhPlus, PhPencilSimple, PhTrash, PhTag, PhTicket } from '@phosphor-icons/vue';
import DialogConfirm from '@ui/DialogConfirm.vue';
import DialogForm from '@ui/DialogForm.vue';
import { ref, reactive, onMounted } from 'vue';
import { useToast } from '@/composables/useToast';
import { ticketsApi, eventsApi, ticketTypesApi } from '@/services';
import type { TicketResponse, EventResponse, TicketTypeResponse, ApiError } from '@/types';
import { formatDateTime } from '@/utils/formatters';

// Tab state
const activeTab = ref<'types' | 'tickets'>('types');

// ========== TICKET TYPES STATE ==========
const typeItems = ref<TicketTypeResponse[]>([]);
const typeLoading = ref(false);
const typeSaving = ref(false);
const typeEditingId = ref<number | null>(null);
const typeDeletingId = ref<number | null>(null);
const typeForm = reactive({ name: '' });
const typeFormDialog = ref<InstanceType<typeof DialogForm> | null>(null);
const typeDeleteDialog = ref<InstanceType<typeof DialogConfirm> | null>(null);

// ========== TICKETS STATE ==========
const ticketItems = ref<TicketResponse[]>([]);
const events = ref<EventResponse[]>([]);
const ticketTypes = ref<TicketTypeResponse[]>([]);
const ticketLoading = ref(false);
const ticketSaving = ref(false);
const ticketEditingId = ref<number | null>(null);
const ticketDeletingId = ref<number | null>(null);
const ticketForm = reactive({
  price: 0,
  availableQuantity: 0,
  startSaleDate: '',
  endSaleDate: '',
  eventId: 0,
  ticketTypeId: 0,
});
const ticketFormDialog = ref<InstanceType<typeof DialogForm> | null>(null);
const ticketDeleteDialog = ref<InstanceType<typeof DialogConfirm> | null>(null);

const { show: showToast } = useToast();

// ========== TICKET TYPES FUNCTIONS ==========
async function loadTicketTypes() {
  typeLoading.value = true;
  try {
    typeItems.value = await ticketTypesApi.getAll();
  } catch {
    showToast('error', 'Errore nel caricamento dei ticket types.');
  } finally {
    typeLoading.value = false;
  }
}

function openTypeCreate() {
  typeEditingId.value = null;
  typeForm.name = '';
  typeFormDialog.value?.showModal();
}

function openTypeEdit(item: TicketTypeResponse) {
  typeEditingId.value = item.id;
  typeForm.name = item.name;
  typeFormDialog.value?.showModal();
}

async function saveType() {
  if (!typeForm.name.trim()) return;
  typeSaving.value = true;
  try {
    if (typeEditingId.value !== null) {
      await ticketTypesApi.update(typeEditingId.value, { name: typeForm.name });
      showToast('success', 'Ticket type aggiornato.');
    } else {
      await ticketTypesApi.create({ name: typeForm.name });
      showToast('success', 'Ticket type creato.');
    }
    typeFormDialog.value?.close();
    await loadTicketTypes();
  } catch (err) {
    const e = err as ApiError;
    showToast('error', e.fieldErrors?.join(', ') || e.message || 'Errore nel salvataggio.');
  } finally {
    typeSaving.value = false;
  }
}

function confirmTypeDelete(id: number) {
  typeDeletingId.value = id;
  typeDeleteDialog.value?.showModal();
}

async function deleteType() {
  if (typeDeletingId.value === null) return;
  try {
    await ticketTypesApi.delete(typeDeletingId.value);
    showToast('success', 'Ticket type eliminato.');
    typeDeleteDialog.value?.close();
    await loadTicketTypes();
  } catch {
    showToast('error', 'Errore nella eliminazione.');
  }
}

// ========== TICKETS FUNCTIONS ==========
async function loadTickets() {
  ticketLoading.value = true;
  try {
    const [t, e, tt] = await Promise.all([
      ticketsApi.getAll(),
      eventsApi.getAll(),
      ticketTypesApi.getAll(),
    ]);
    ticketItems.value = t;
    events.value = e;
    ticketTypes.value = tt;
  } catch {
    showToast('error', 'Errore nel caricamento.');
  } finally {
    ticketLoading.value = false;
  }
}

function openTicketCreate() {
  ticketEditingId.value = null;
  ticketForm.price = 0;
  ticketForm.availableQuantity = 0;
  ticketForm.startSaleDate = '';
  ticketForm.endSaleDate = '';
  ticketForm.eventId = events.value[0]?.id ?? 0;
  ticketForm.ticketTypeId = ticketTypes.value[0]?.id ?? 0;
  ticketFormDialog.value?.showModal();
}

function openTicketEdit(item: TicketResponse) {
  ticketEditingId.value = item.id;
  ticketForm.price = item.price;
  ticketForm.availableQuantity = item.availableQuantity;
  ticketForm.startSaleDate = formatDateTime(item.startSaleDate, 'input');
  ticketForm.endSaleDate = formatDateTime(item.endSaleDate, 'input');
  ticketForm.eventId = item.eventId;
  ticketForm.ticketTypeId = item.ticketTypeId;
  ticketFormDialog.value?.showModal();
}

async function saveTicket() {
  if (!ticketForm.endSaleDate || ticketForm.eventId === 0 || ticketForm.ticketTypeId === 0) return;
  ticketSaving.value = true;
  try {
    const body = {
      price: ticketForm.price,
      availableQuantity: ticketForm.availableQuantity,
      startSaleDate: ticketForm.startSaleDate || undefined,
      endSaleDate: ticketForm.endSaleDate,
      eventId: ticketForm.eventId,
      ticketTypeId: ticketForm.ticketTypeId,
    };
    if (ticketEditingId.value !== null) {
      await ticketsApi.update(ticketEditingId.value, body);
      showToast('success', 'Ticket aggiornato.');
    } else {
      await ticketsApi.create(body);
      showToast('success', 'Ticket creato.');
    }
    ticketFormDialog.value?.close();
    await loadTickets();
  } catch (err) {
    const e = err as ApiError;
    showToast('error', e.fieldErrors?.join(', ') || e.message || 'Errore nel salvataggio.');
  } finally {
    ticketSaving.value = false;
  }
}

function confirmTicketDelete(id: number) {
  ticketDeletingId.value = id;
  ticketDeleteDialog.value?.showModal();
}

async function deleteTicket() {
  if (ticketDeletingId.value === null) return;
  try {
    await ticketsApi.delete(ticketDeletingId.value);
    showToast('success', 'Ticket eliminato.');
    ticketDeleteDialog.value?.close();
    await loadTickets();
  } catch {
    showToast('error', 'Errore nella eliminazione.');
  }
}

onMounted(() => {
  if (
    window.location.pathname.includes('tickets') &&
    !window.location.pathname.includes('ticket-types')
  ) {
    activeTab.value = 'tickets';
  }
  loadTicketTypes();
  loadTickets();
});
</script>

<template>
  <div>
    <!-- Tabs -->
    <div class="tabs-boxed mb-8 tabs w-fit">
      <button
        class="tab"
        :class="{ 'tab-active': activeTab === 'types' }"
        @click="activeTab = 'types'"
      >
        Tipi Biglietti
      </button>
      <button
        class="tab"
        :class="{ 'tab-active': activeTab === 'tickets' }"
        @click="activeTab = 'tickets'"
      >
        Biglietti
      </button>
    </div>

    <!-- TICKET TYPES TAB -->
    <div v-show="activeTab === 'types'">
      <div class="mb-8 flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
        <div>
          <h2 class="text-3xl font-bold text-base-content">Tipi Biglietti</h2>
          <p class="mt-1 text-base-content/60">Gestione categorie biglietti</p>
        </div>
        <button
          class="btn btn-block gap-2 btn-primary sm:btn-wide sm:btn-md"
          @click="openTypeCreate"
        >
          <PhPlus :size="16" />
          Nuovo tipo
        </button>
      </div>

      <div v-if="typeLoading" class="flex justify-center py-20">
        <span class="loading loading-lg loading-spinner text-primary"></span>
      </div>

      <div v-else class="card bg-base-100 shadow">
        <div class="card-body p-0">
          <div class="overflow-x-auto">
            <table class="table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Nome</th>
                  <th>Creato</th>
                  <th>Azioni</th>
                </tr>
              </thead>
              <tbody>
                <tr v-if="typeItems.length === 0">
                  <td colspan="4">
                    <div class="flex flex-col items-center gap-2 py-12 text-base-content/30">
                      <PhTag :size="40" />
                      <p class="text-sm">Nessun tipo biglietto trovato.</p>
                    </div>
                  </td>
                </tr>
                <tr v-for="item in typeItems" :key="item.id" class="hover">
                  <td class="font-mono text-xs text-base-content/60">{{ item.id }}</td>
                  <td class="font-semibold">{{ item.name }}</td>
                  <td class="text-xs text-base-content/60">{{ formatDateTime(item.createdAt, 'date') }}</td>
                  <td>
                    <div class="flex gap-1">
                      <button class="btn gap-1 btn-outline btn-xs" @click="openTypeEdit(item)">
                        <PhPencilSimple :size="12" />
                        Modifica
                      </button>
                      <button
                        class="btn gap-1 btn-outline btn-xs btn-error"
                        @click="confirmTypeDelete(item.id)"
                      >
                        <PhTrash :size="12" />
                        Elimina
                      </button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <!-- Type Form Dialog -->
      <DialogForm
        ref="typeFormDialog"
        :title="typeEditingId !== null ? 'Modifica tipo ticket' : 'Nuovo tipo ticket'"
        :loading="typeSaving"
        @submit="saveType"
        @cancel="typeFormDialog?.close()"
      >
        <div class="form-control mb-3">
          <label class="label"><span class="label-text">Nome *</span></label>
          <input v-model="typeForm.name" type="text" class="input-bordered input w-full" />
        </div>
      </DialogForm>

      <!-- Type Delete Dialog -->
      <DialogConfirm
        ref="typeDeleteDialog"
        title="Conferma eliminazione"
        message="Questa azione non può essere annullata."
        confirm-label="Elimina"
        @confirm="deleteType"
        @cancel="typeDeleteDialog?.close()"
      />
    </div>

    <!-- TICKETS TAB -->
    <div v-show="activeTab === 'tickets'">
      <div class="mb-8 flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
        <div>
          <h2 class="text-3xl font-bold text-base-content">Biglietti</h2>
          <p class="mt-1 text-base-content/60">Gestione biglietti per eventi</p>
        </div>
        <button
          class="btn btn-block gap-2 btn-primary sm:btn-wide sm:btn-md"
          @click="openTicketCreate"
        >
          <PhPlus :size="16" />
          Nuovo biglietto
        </button>
      </div>

      <div v-if="ticketLoading" class="flex justify-center py-20">
        <span class="loading loading-lg loading-spinner text-primary"></span>
      </div>

      <div v-else class="card bg-base-100 shadow">
        <div class="card-body p-0">
          <div class="overflow-x-auto">
            <table class="table">
              <thead>
                <tr>
                  <th>Evento</th>
                  <th>Tipo</th>
                  <th>Prezzo</th>
                  <th>Disponibili</th>
                  <th>Inizio vendita</th>
                  <th>Fine Vendita</th>
                  <th>Azioni</th>
                </tr>
              </thead>
              <tbody>
                <tr v-if="ticketItems.length === 0">
                  <td colspan="7">
                    <div class="flex flex-col items-center gap-2 py-12 text-base-content/30">
                      <PhTicket :size="40" />
                      <p class="text-sm">Nessun biglietto trovato.</p>
                    </div>
                  </td>
                </tr>
                <tr v-for="item in ticketItems" :key="item.id" class="hover">
                  <td class="font-semibold">{{ item.eventName }}</td>
                  <td>
                    <span class="badge badge-outline badge-sm">{{ item.ticketTypeName }}</span>
                  </td>
                  <td class="font-mono">€ {{ item.price.toFixed(2) }}</td>
                  <td>{{ item.availableQuantity }}</td>
                  <td class="text-xs text-base-content/60">
                    {{ item.startSaleDate ? formatDateTime(item.startSaleDate) : '—' }}
                  </td>
                  <td class="text-xs text-base-content/60">{{ formatDateTime(item.endSaleDate) }}</td>
                  <td>
                    <div class="flex gap-1">
                      <button class="btn gap-1 btn-outline btn-xs" @click="openTicketEdit(item)">
                        <PhPencilSimple :size="12" />
                        Modifica
                      </button>
                      <button
                        class="btn gap-1 btn-outline btn-xs btn-error"
                        @click="confirmTicketDelete(item.id)"
                      >
                        <PhTrash :size="12" />
                        Elimina
                      </button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <!-- Ticket Form Dialog -->
      <DialogForm
        ref="ticketFormDialog"
        :title="ticketEditingId !== null ? 'Modifica biglietto' : 'Nuovo biglietto'"
        :loading="ticketSaving"
        @submit="saveTicket"
        @cancel="ticketFormDialog?.close()"
      >
        <div class="form-control mb-3">
          <label class="label"><span class="label-text">Evento *</span></label>
          <select v-model="ticketForm.eventId" class="select-bordered select w-full">
            <option :value="0" disabled>Seleziona evento</option>
            <option v-for="e in events" :key="e.id" :value="e.id">{{ e.name }}</option>
          </select>
        </div>

        <div class="form-control mb-3">
          <label class="label"><span class="label-text">Tipo biglietto *</span></label>
          <select v-model="ticketForm.ticketTypeId" class="select-bordered select w-full">
            <option :value="0" disabled>Seleziona tipo</option>
            <option v-for="tt in ticketTypes" :key="tt.id" :value="tt.id">{{ tt.name }}</option>
          </select>
        </div>

        <div class="mb-3 grid grid-cols-2 gap-3">
          <div class="form-control">
            <label class="label"><span class="label-text">Prezzo (€) *</span></label>
            <input
              v-model.number="ticketForm.price"
              type="number"
              min="0"
              step="0.01"
              class="input-bordered input w-full"
            />
          </div>
          <div class="form-control">
            <label class="label"><span class="label-text">Quantità disponibile *</span></label>
            <input
              v-model.number="ticketForm.availableQuantity"
              type="number"
              min="0"
              class="input-bordered input w-full"
            />
          </div>
        </div>

        <div class="mb-4 grid grid-cols-2 gap-3">
          <div class="form-control">
            <label class="label"><span class="label-text">Inizio vendita</span></label>
            <input
              v-model="ticketForm.startSaleDate"
              type="datetime-local"
              class="input-bordered input w-full"
            />
          </div>
          <div class="form-control">
            <label class="label"><span class="label-text">Fine vendita *</span></label>
            <input
              v-model="ticketForm.endSaleDate"
              type="datetime-local"
              class="input-bordered input w-full"
            />
          </div>
        </div>
      </DialogForm>

      <!-- Ticket Delete Dialog -->
      <DialogConfirm
        ref="ticketDeleteDialog"
        title="Conferma eliminazione"
        message="Questa azione non può essere annullata."
        confirm-label="Elimina"
        @confirm="deleteTicket"
        @cancel="ticketDeleteDialog?.close()"
      />
    </div>
  </div>
</template>
