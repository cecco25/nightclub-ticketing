<script setup lang="ts">
import { PhPlus, PhTrash, PhCreditCard, PhCheckCircle } from '@phosphor-icons/vue';
import DialogConfirm from '@ui/DialogConfirm.vue';
import DialogForm from '@ui/DialogForm.vue';
import { ref, reactive, onMounted } from 'vue';
import { useDialog } from '@/composables/useDialog';
import { useToast } from '@/composables/useToast';
import { purchasesApi, usersApi, ticketsApi } from '@/services';
import type { PurchaseResponse, UserResponse, TicketResponse, ApiError } from '@/types';
import { formatDateTime } from '@/utils/formatters';
import { getStatusBadgeClass } from '@/utils/ui';

const items = ref<PurchaseResponse[]>([]);
const users = ref<UserResponse[]>([]);
const tickets = ref<TicketResponse[]>([]);
const loading = ref(false);
const saving = ref(false);
const deletingId = ref<number | null>(null);
const form = reactive({ currency: 'EUR', userId: 0, ticketId: 0 });

const { show: showToast } = useToast();
const { dialog: formDialog, open: openFormDialog, close: closeFormDialog } = useDialog();
const { dialog: deleteDialog, open: openDeleteDialog, close: closeDeleteDialog } = useDialog();

async function load() {
  loading.value = true;
  try {
    const [p, u, t] = await Promise.all([
      purchasesApi.getAll(),
      usersApi.getAll(),
      ticketsApi.getAll(),
    ]);
    items.value = p;
    users.value = u;
    tickets.value = t;
  } catch {
    showToast('error', 'Errore nel caricamento.');
  } finally {
    loading.value = false;
  }
}

onMounted(load);

function openCreate() {
  form.currency = 'EUR';
  form.userId = users.value[0]?.id ?? 0;
  form.ticketId = tickets.value[0]?.id ?? 0;
  openFormDialog();
}

function closeForm() {
  closeFormDialog();
}

async function save() {
  if (form.userId === 0 || form.ticketId === 0) return;
  saving.value = true;
  try {
    await purchasesApi.create({
      currency: form.currency,
      userId: form.userId,
      ticketId: form.ticketId,
    });
    showToast('success', 'Acquisto registrato.');
    closeForm();
    await load();
  } catch (err) {
    const e = err as ApiError;
    showToast('error', e.fieldErrors?.join(', ') || e.message || 'Errore nel salvataggio.');
  } finally {
    saving.value = false;
  }
}

function confirmDelete(id: number) {
  deletingId.value = id;
  openDeleteDialog();
}

async function deleteItem() {
  if (deletingId.value === null) return;
  try {
    await purchasesApi.delete(deletingId.value);
    showToast('success', 'Acquisto eliminato.');
    closeDeleteDialog();
    await load();
  } catch {
    showToast('error', 'Errore nella eliminazione.');
  }
}

async function validatePurchase(id: number) {
  try {
    await purchasesApi.validate(id);
    showToast('success', 'Biglietto validato all\'ingresso.');
    await load();
  } catch {
    showToast('error', 'Errore nella validazione.');
  }
}

const ticketLabel = (t: TicketResponse) =>
  `#${t.id} — ${t.eventName} (${t.ticketTypeName}) €${t.price}`;
</script>

<template>
  <div>
    <div class="mb-8 flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
      <div>
        <h2 class="text-3xl font-bold text-base-content">Acquisti</h2>
        <p class="mt-1 text-base-content/60">Gestione acquisti biglietti</p>
      </div>
      <button class="btn btn-block gap-2 btn-primary sm:btn-wide sm:btn-md" @click="openCreate">
        <PhPlus :size="16" />
        Nuovo acquisto
      </button>
    </div>

    <div v-if="loading" class="flex justify-center py-20">
      <span class="loading loading-lg loading-spinner text-primary"></span>
    </div>

    <div v-else class="card bg-base-100 shadow">
      <div class="card-body p-0">
        <div class="overflow-x-auto">
          <table class="table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Utente</th>
                <th>Ticket</th>
                <th>Importo</th>
                <th>Stato</th>
                <th>Verificato</th>
                <th>Validato</th>
                <th>Data</th>
                <th>Azioni</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="items.length === 0">
                <td colspan="8">
                  <div class="flex flex-col items-center gap-2 py-12 text-base-content/30">
                    <PhCreditCard :size="40" />
                    <p class="text-sm">Nessun acquisto trovato.</p>
                  </div>
                </td>
              </tr>
              <tr v-for="item in items" :key="item.id" class="hover">
                <td class="font-mono text-xs text-base-content/60">{{ item.id }}</td>
                <td class="text-sm">{{ item.userEmail }}</td>
                <td class="font-mono text-xs">#{{ item.ticketId }}</td>
                <td class="font-mono">{{ item.totalAmount }} {{ item.currency }}</td>
                <td>
                  <span :class="['badge badge-sm', getStatusBadgeClass(item.status)]">
                    {{ item.status }}
                  </span>
                </td>
                <td>
                  <span v-if="item.verified" class="badge badge-sm badge-success">Sì</span>
                  <span v-else class="badge badge-ghost badge-sm">No</span>
                </td>
                <td>
                  <span v-if="item.validatedAt" class="badge badge-sm badge-info">
                    {{ formatDateTime(item.validatedAt, 'date') }}
                  </span>
                  <span v-else class="badge badge-ghost badge-sm">—</span>
                </td>
                <td class="text-xs text-base-content/60">{{ formatDateTime(item.createdAt, 'date') }}</td>
                <td class="flex gap-1">
                  <button
                    v-if="item.status === 'COMPLETED' && !item.validatedAt"
                    class="btn gap-1 btn-outline btn-xs btn-success"
                    @click="validatePurchase(item.id)"
                  >
                    <PhCheckCircle :size="12" />
                    Valida
                  </button>
                  <button
                    class="btn gap-1 btn-outline btn-xs btn-error"
                    @click="confirmDelete(item.id)"
                  >
                    <PhTrash :size="12" />
                    Elimina
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <!-- Form Dialog -->
    <DialogForm
      ref="formDialog"
      :title="'Nuovo acquisto'"
      :loading="saving"
      @submit="save"
      @cancel="formDialog?.close()"
    >
      <div class="form-control mb-3">
        <label class="label"><span class="label-text">Utente *</span></label>
        <select v-model="form.userId" class="select-bordered select w-full">
          <option :value="0" disabled>Seleziona utente</option>
          <option v-for="u in users" :key="u.id" :value="u.id">
            {{ u.name }} {{ u.surname }} ({{ u.email }})
          </option>
        </select>
      </div>

      <div class="form-control mb-3">
        <label class="label"><span class="label-text">Ticket *</span></label>
        <select v-model="form.ticketId" class="select-bordered select w-full">
          <option :value="0" disabled>Seleziona ticket</option>
          <option v-for="t in tickets" :key="t.id" :value="t.id">
            {{ ticketLabel(t) }}
          </option>
        </select>
      </div>

      <div class="form-control mb-4">
        <label class="label"><span class="label-text">Valuta</span></label>
        <input
          v-model="form.currency"
          type="text"
          class="input-bordered input w-full"
          placeholder="EUR"
        />
      </div>
    </DialogForm>

    <!-- Delete Confirm Dialog -->
    <DialogConfirm
      ref="deleteDialog"
      title="Conferma eliminazione"
      message="Questa azione non può essere annullata."
      confirm-label="Elimina"
      @confirm="deleteItem"
      @cancel="deleteDialog?.close()"
    />
  </div>
</template>
