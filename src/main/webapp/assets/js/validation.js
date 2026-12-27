document.addEventListener('submit', function (event) {
  const form = event.target;
  if (!form.matches('form[action$="/payment"]')) return;
  const card = form.cardNumber.value.replace(/\D/g, '');
  const cvv = form.cvv.value;
  const expiry = form.expiry.value;
  if (card.length < 13 || !/^\d{3,4}$/.test(cvv) || !/^(0[1-9]|1[0-2])\/\d{2}$/.test(expiry)) {
    event.preventDefault();
    alert('Please enter a valid card number, expiry date, and CVV.');
  }
});
