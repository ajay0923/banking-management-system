export default function Modal({ title, children, onClose, actions }) {
  return (
    <div className="modalBackdrop" role="presentation" onMouseDown={onClose}>
      <section className="modalPanel" role="dialog" aria-modal="true" onMouseDown={(event) => event.stopPropagation()}>
        <div className="modalHeader">
          <h2>{title}</h2>
          <button className="iconButton" type="button" onClick={onClose} title="Close">
            x
          </button>
        </div>
        <div>{children}</div>
        {actions && <div className="modalActions">{actions}</div>}
      </section>
    </div>
  );
}
