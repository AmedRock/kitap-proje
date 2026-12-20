// Dört çizim tek dosyada, CSS arka plan konumuyla ilgili kısmı gösterir.
function Cizim({ tur }) {
  return <span className={'cizim cizim-' + tur} aria-hidden="true" />
}

export default Cizim
