document.querySelectorAll('input[name="quantity"]').forEach(function (input) {
  input.addEventListener('change', function () {
    input.closest('form').submit();
  });
});
