package com.purplerupter.bacchanalianmobs.aitemplate;

public class ConsumerBoilerPlate {
    public static final class Result1<A> {
        private final A a;

        public Result1(A a) {
            this.a = a;
        }

        public A a() { return a; }
    }

    public static final class Result2<A, B> {
        private final A a;
        private final B b;

        public Result2(A a, B b) {
            this.a = a;
            this.b = b;
        }

        public A a() { return a; }
        public B b() { return b; }
    }

    public static final class Result3<A, B, C> {
        private final A a;
        private final B b;
        private final C c;

        public Result3(A a, B b, C c) {
            this.a = a;
            this.b = b;
            this.c = c;
        }

        public A a() { return a; }
        public B b() { return b; }
        public C c() { return c; }
    }

    public static final class Result4<A, B, C, D> {
        private final A a;
        private final B b;
        private final C c;
        private final D d;

        public Result4(A a, B b, C c, D d) {
            this.a = a;
            this.b = b;
            this.c = c;
            this.d = d;
        }

        public A a() { return a; }
        public B b() { return b; }
        public C c() { return c; }
        public D d() { return d; }
    }

    public static final class Result5<A, B, C, D, E> {
        private final A a;
        private final B b;
        private final C c;
        private final D d;
        private final E e;

        public Result5(A a, B b, C c, D d, E e) {
            this.a = a;
            this.b = b;
            this.c = c;
            this.d = d;
            this.e = e;
        }

        public A a() { return a; }
        public B b() { return b; }
        public C c() { return c; }
        public D d() { return d; }
        public E e() { return e; }
    }
}