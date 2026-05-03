import Modal from './Modal.jsx';

export default function ConfirmDialog({ title, message, confirmLabel = 'Confirm', onCancel, onConfirm, loading }) {
  return (
    <Modal
      title={title}
      onClose={onCancel}
      actions={
        <>
          <button className="ghostButton" type="button" onClick={onCancel}>
            Cancel
          </button>
          <button className="dangerButton" type="button" onClick={onConfirm} disabled={loading}>
            {loading ? 'Working' : confirmLabel}
          </button>
        </>
      }
    >
      <p>{message}</p>
    </Modal>
  );
}
